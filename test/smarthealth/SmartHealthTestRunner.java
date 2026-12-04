package smarthealth;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import smarthealth.config.DatabaseConnection;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.model.AktivitasFisik;
import smarthealth.model.AktivitasHarian;
import smarthealth.model.CatatanHarian;
import smarthealth.model.IntensitasOlahraga;
import smarthealth.model.JenisKelamin;
import smarthealth.model.JenisTarget;
import smarthealth.model.KonsumsiAir;
import smarthealth.model.Pengguna;
import smarthealth.model.PolaMakan;
import smarthealth.model.PrioritasRekomendasi;
import smarthealth.model.RekomendasiKebiasaan;
import smarthealth.model.StrategiTarget;
import smarthealth.model.TargetMenaikkanBerat;
import smarthealth.model.TargetMenjagaBerat;
import smarthealth.model.TargetMenurunkanBerat;
import smarthealth.model.TingkatAktivitas;
import smarthealth.model.WaktuIstirahat;
import smarthealth.model.WaktuMakan;
import smarthealth.repository.AktivitasRepository;
import smarthealth.repository.PenggunaRepository;
import smarthealth.service.KalkulatorKesehatan;
import smarthealth.service.MesinRekomendasi;
import smarthealth.service.RingkasanAnalisisHarian;

/**
 * Runner pengujian otomatis untuk 14 skenario uji (T01-T14) UAS PBO Tema D03.
 */
public class SmartHealthTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("===================================================================");
        System.out.println("  SMARTHEALTHLIFE - PENGUJIAN OTOMATIS 14 SKENARIO (T01 - T14)");
        System.out.println("===================================================================");

        runCase("T01", "Validasi Encapsulation: Berat badan negatif melempar exception", SmartHealthTestRunner::test01BeratNegatif);
        runCase("T02", "Validasi Encapsulation: Kualitas tidur di luar 1-5 melempar exception", SmartHealthTestRunner::test02KualitasTidurInvalid);
        runCase("T03", "Validasi Encapsulation: Nama kosong & usia invalid melempar exception", SmartHealthTestRunner::test03NamaDanUsiaInvalid);
        runCase("T04", "Kalkulasi BMI & klasifikasi kategori berat badan", SmartHealthTestRunner::test04KalkulasiBmi);
        runCase("T05", "Kalkulasi BMR Mifflin-St Jeor & TDEE pria/wanita", SmartHealthTestRunner::test05KalkulasiBmrTdee);
        runCase("T06", "Polymorphism StrategiTarget (Defisit aman, Seimbang, Surplus)", SmartHealthTestRunner::test06PolymorphismStrategiTarget);
        runCase("T07", "Inheritance & Polymorphism dampak kalori pada 4 subclass AktivitasHarian", SmartHealthTestRunner::test07PolymorphismAktivitas);
        runCase("T08", "Composition CatatanHarian: agregasi masuk, keluar, netto, air, tidur", SmartHealthTestRunner::test08CompositionCatatanHarian);
        runCase("T09", "MesinRekomendasi pola hidup kurang sehat menghasilkan prioritas TINGGI", SmartHealthTestRunner::test09RekomendasiKurangSehat);
        runCase("T10", "MesinRekomendasi pola hidup ideal menghasilkan skor >= 85 & APRESIASI", SmartHealthTestRunner::test10RekomendasiIdeal);
        runCase("T11", "Integrasi MySQL JDBC: PenggunaRepository CRUD & cleanup", SmartHealthTestRunner::test11PenggunaRepositoryCrud);
        runCase("T12", "Integrasi MySQL JDBC: AktivitasRepository polimorfik CRUD & evaluasi", SmartHealthTestRunner::test12AktivitasRepositoryCrud);
        runCase("T13", "Evaluasi Total Protein Harian & kontrak polimorfik DapatDievaluasi", SmartHealthTestRunner::test13EvaluasiProteinDanKontribusi);
        runCase("T14", "Statistik riwayat_evaluasi (getStatistikEvaluasi) pada MySQL nyata", SmartHealthTestRunner::test14StatistikRiwayatEvaluasi);

        System.out.println("-------------------------------------------------------------------");
        System.out.printf("RINGKASAN HASIL: %d PASS, %d FAIL (Total %d skenario)%n",
                passed, failed, passed + failed);
        System.out.println("===================================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runCase(String kode, String deskripsi, TestCase tc) {
        try {
            tc.run();
            passed++;
            System.out.printf("[PASS] %s - %s%n", kode, deskripsi);
        } catch (Throwable t) {
            failed++;
            System.out.printf("[FAIL] %s - %s -> %s%n", kode, deskripsi, t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError(msg);
        }
    }

    private static void assertClose(double expected, double actual, double delta, String msg) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static Pengguna buatPenggunaSample(JenisTarget target) throws DataKesehatanTidakValidException {
        return new Pengguna(
                1,
                "Tester Sehat",
                20,
                JenisKelamin.LAKI_LAKI,
                70.0,
                175.0,
                TingkatAktivitas.SEDANG,
                StrategiTarget.dariJenis(target)
        );
    }

    private static void test01BeratNegatif() {
        boolean thrown = false;
        try {
            new Pengguna("Andi", 21, JenisKelamin.LAKI_LAKI, -10.0, 170.0,
                    TingkatAktivitas.SEDANG, new TargetMenjagaBerat());
        } catch (DataKesehatanTidakValidException ex) {
            thrown = true;
        }
        assertTrue(thrown, "Harusnya melempar DataKesehatanTidakValidException untuk berat negatif.");
    }

    private static void test02KualitasTidurInvalid() {
        boolean thrown = false;
        try {
            new WaktuIstirahat(1, LocalDate.now(), "Tidur Malam", 7.0, 6, "22:00 - 05:00", "");
        } catch (DataKesehatanTidakValidException ex) {
            thrown = true;
        }
        assertTrue(thrown, "Harusnya melempar DataKesehatanTidakValidException untuk kualitas tidur 6.");
    }

    private static void test03NamaDanUsiaInvalid() {
        boolean thrownNama = false;
        try {
            new Pengguna("   ", 20, JenisKelamin.PEREMPUAN, 55.0, 160.0,
                    TingkatAktivitas.RINGAN, new TargetMenjagaBerat());
        } catch (DataKesehatanTidakValidException ex) {
            thrownNama = true;
        }
        boolean thrownUsia = false;
        try {
            new Pengguna("Budi", 2, JenisKelamin.LAKI_LAKI, 55.0, 160.0,
                    TingkatAktivitas.RINGAN, new TargetMenjagaBerat());
        } catch (DataKesehatanTidakValidException ex) {
            thrownUsia = true;
        }
        assertTrue(thrownNama && thrownUsia, "Nama kosong dan usia di luar rentang harus ditolak.");
    }

    private static void test04KalkulasiBmi() {
        KalkulatorKesehatan k = new KalkulatorKesehatan();
        double bmi = k.hitungBMI(68.0, 172.0);
        assertClose(22.99, bmi, 0.05, "BMI 68kg/172cm");
        assertTrue("Normal (Ideal)".equals(k.kategoriBMI(bmi)), "Kategori BMI harus Normal (Ideal)");
        assertTrue("Kurus (Underweight)".equals(k.kategoriBMI(17.2)), "Kategori kurus salah");
        assertTrue("Berlebih (Overweight)".equals(k.kategoriBMI(27.0)), "Kategori overweight salah");
        assertTrue("Obesitas".equals(k.kategoriBMI(31.5)), "Kategori obesitas salah");
    }

    private static void test05KalkulasiBmrTdee() throws Exception {
        KalkulatorKesehatan k = new KalkulatorKesehatan();
        Pengguna pria = buatPenggunaSample(JenisTarget.MENJAGA_BERAT);
        // BMR pria = 10*70 + 6.25*175 - 5*20 + 5 = 700 + 1093.75 - 100 + 5 = 1698.75
        assertClose(1698.75, k.hitungBMR(pria), 0.1, "BMR pria");
        assertClose(1698.75 * 1.55, k.hitungTDEE(pria), 0.2, "TDEE pria");

        Pengguna wanita = new Pengguna("Siti", 21, JenisKelamin.PEREMPUAN, 55.0, 160.0,
                TingkatAktivitas.RINGAN, new TargetMenjagaBerat());
        // BMR wanita = 550 + 1000 - 105 - 161 = 1284
        assertClose(1284.0, k.hitungBMR(wanita), 0.1, "BMR wanita");
    }

    private static void test06PolymorphismStrategiTarget() {
        StrategiTarget turun = new TargetMenurunkanBerat();
        StrategiTarget jaga = new TargetMenjagaBerat();
        StrategiTarget naik = new TargetMenaikkanBerat();

        // Uji batas aman minimum 1200 kkal untuk perempuan saat TDEE rendah
        assertClose(1200.0, turun.hitungTargetKalori(1400.0, JenisKelamin.PEREMPUAN), 0.1, "Batas aman wanita");
        assertClose(1500.0, turun.hitungTargetKalori(1600.0, JenisKelamin.LAKI_LAKI), 0.1, "Batas aman pria");
        assertClose(2100.0, jaga.hitungTargetKalori(2100.0, JenisKelamin.LAKI_LAKI), 0.1, "Target menjaga");
        assertClose(2500.0, naik.hitungTargetKalori(2100.0, JenisKelamin.LAKI_LAKI), 0.1, "Target menaikkan");
    }

    private static void test07PolymorphismAktivitas() throws Exception {
        LocalDate tgl = LocalDate.now();
        AktivitasHarian fisik = new AktivitasFisik(1, tgl, "Lari", 30, IntensitasOlahraga.SEDANG, 70.0, "");
        AktivitasHarian makan = new PolaMakan(1, tgl, "Nasi Ayam", 650.0, 35.0, WaktuMakan.MAKAN_SIANG, "");
        AktivitasHarian air = new KonsumsiAir(1, tgl, "Air Putih", 600, "10:00", "");
        AktivitasHarian tidur = new WaktuIstirahat(1, tgl, "Tidur Malam", 8.0, 5, "22:00 - 06:00", "");

        assertTrue(fisik.hitungDampakKalori() < 0, "Aktivitas fisik harus berdampak kalori negatif");
        assertClose(650.0, makan.hitungDampakKalori(), 0.01, "Pola makan berdampak kalori positif");
        assertClose(0.0, air.hitungDampakKalori(), 0.01, "Konsumsi air tidak menambah kalori");
        assertClose(0.0, tidur.hitungDampakKalori(), 0.01, "Istirahat tidak menambah kalori");
    }

    private static void test08CompositionCatatanHarian() throws Exception {
        LocalDate tgl = LocalDate.now();
        CatatanHarian catatan = new CatatanHarian(tgl);
        catatan.tambahAktivitas(new PolaMakan(1, tgl, "Sarapan", 500, 20, WaktuMakan.SARAPAN, ""));
        catatan.tambahAktivitas(new PolaMakan(1, tgl, "Makan Siang", 700, 35, WaktuMakan.MAKAN_SIANG, ""));
        catatan.tambahAktivitas(new AktivitasFisik(1, tgl, "Jogging", 30, IntensitasOlahraga.SEDANG, 70.0, ""));
        catatan.tambahAktivitas(new KonsumsiAir(1, tgl, "Minum", 1800, "12:00", ""));
        catatan.tambahAktivitas(new WaktuIstirahat(1, tgl, "Tidur", 7.5, 4, "22:30 - 06:00", ""));

        assertClose(1200.0, catatan.getTotalKaloriMasuk(), 0.01, "Total kalori masuk");
        assertTrue(catatan.getTotalKaloriKeluar() > 200, "Total kalori keluar harus > 200");
        assertClose(1200.0 - catatan.getTotalKaloriKeluar(), catatan.getKaloriNetto(), 0.01, "Kalori netto");
        assertTrue(catatan.getTotalAirMl() == 1800, "Total air harus 1800 ml");
        assertClose(7.5, catatan.getTotalTidurJam(), 0.01, "Total tidur 7.5 jam");
        assertTrue(catatan.getTotalDurasiOlahragaMenit() == 30, "Total olahraga 30 menit");
    }

    private static void test09RekomendasiKurangSehat() throws Exception {
        Pengguna u = buatPenggunaSample(JenisTarget.MENJAGA_BERAT);
        LocalDate tgl = LocalDate.now();
        CatatanHarian buruk = new CatatanHarian(tgl);
        buruk.tambahAktivitas(new KonsumsiAir(1, tgl, "Sedikit Air", 400, "11:00", ""));
        buruk.tambahAktivitas(new WaktuIstirahat(1, tgl, "Begadang", 4.0, 2, "02:00 - 06:00", ""));

        MesinRekomendasi mesin = new MesinRekomendasi();
        RingkasanAnalisisHarian ringkasan = mesin.analisisHarian(u, buruk);

        assertTrue(ringkasan.getSkorKesehatan() < 45, "Skor pola hidup buruk harus < 45, aktual=" + ringkasan.getSkorKesehatan());
        boolean adaPrioritasTinggi = ringkasan.getRekomendasi().stream()
                .anyMatch(r -> r.getPrioritas() == PrioritasRekomendasi.TINGGI);
        assertTrue(adaPrioritasTinggi, "Harus ada rekomendasi prioritas TINGGI");
    }

    private static void test10RekomendasiIdeal() throws Exception {
        Pengguna u = buatPenggunaSample(JenisTarget.MENJAGA_BERAT);
        KalkulatorKesehatan k = new KalkulatorKesehatan();
        double targetKalori = k.hitungTargetKalori(u);
        int targetAir = k.hitungTargetAirMl(u, 45);

        LocalDate tgl = LocalDate.now();
        CatatanHarian ideal = new CatatanHarian(tgl);
        ideal.tambahAktivitas(new AktivitasFisik(1, tgl, "Jogging", 45, IntensitasOlahraga.SEDANG, u.getBeratKg(), ""));
        double bakar = ideal.getTotalKaloriKeluar();
        ideal.tambahAktivitas(new PolaMakan(1, tgl, "Menu Sehat Harian", targetKalori + bakar, 90, WaktuMakan.MAKAN_SIANG, ""));
        ideal.tambahAktivitas(new KonsumsiAir(1, tgl, "Hidrasi Penuh", targetAir, "08:00 - 20:00", ""));
        ideal.tambahAktivitas(new WaktuIstirahat(1, tgl, "Tidur Nyenyak", 8.0, 5, "22:00 - 06:00", ""));

        MesinRekomendasi mesin = new MesinRekomendasi(k);
        RingkasanAnalisisHarian ringkasan = mesin.analisisHarian(u, ideal);

        assertTrue(ringkasan.getSkorKesehatan() >= 85, "Skor pola hidup ideal harus >= 85, aktual=" + ringkasan.getSkorKesehatan());
        assertTrue("Sangat Sehat".equals(ringkasan.getStatusHarian()), "Status harus Sangat Sehat");
        boolean adaApresiasi = ringkasan.getRekomendasi().stream()
                .anyMatch(r -> r.getPrioritas() == PrioritasRekomendasi.APRESIASI);
        assertTrue(adaApresiasi, "Harus ada item APRESIASI pada kondisi ideal");
    }

    private static void test11PenggunaRepositoryCrud() throws Exception {
        DatabaseConnection.initializeDatabaseIfNeeded();
        PenggunaRepository repo = new PenggunaRepository();
        Pengguna dummy = new Pengguna(
                "__TEST_USER_PBO__",
                22,
                JenisKelamin.LAKI_LAKI,
                72.0,
                176.0,
                TingkatAktivitas.AKTIF,
                StrategiTarget.dariJenis(JenisTarget.MENURUNKAN_BERAT)
        );
        Pengguna inserted = repo.insert(dummy);
        assertTrue(inserted.getId() > 0, "ID pengguna hasil insert harus > 0");

        try {
            Pengguna fetched = repo.findById(inserted.getId());
            assertTrue(fetched != null && "__TEST_USER_PBO__".equals(fetched.getNama()), "FindById gagal membaca data");

            fetched.setBeratKg(70.5);
            fetched.setStrategiTarget(StrategiTarget.dariJenis(JenisTarget.MENJAGA_BERAT));
            repo.update(fetched);

            Pengguna updated = repo.findById(inserted.getId());
            assertClose(70.5, updated.getBeratKg(), 0.01, "Update berat gagal");
            assertTrue(updated.getStrategiTarget().getJenisTarget() == JenisTarget.MENJAGA_BERAT, "Update strategi gagal");
        } finally {
            repo.delete(inserted.getId());
        }
        assertTrue(repo.findById(inserted.getId()) == null, "Data dummy harus terhapus setelah cleanup");
    }

    private static void test12AktivitasRepositoryCrud() throws Exception {
        DatabaseConnection.initializeDatabaseIfNeeded();
        PenggunaRepository userRepo = new PenggunaRepository();
        AktivitasRepository actRepo = new AktivitasRepository();

        Pengguna dummyUser = userRepo.insert(new Pengguna(
                "__TEST_USER_AKTIVITAS__",
                20,
                JenisKelamin.PEREMPUAN,
                58.0,
                162.0,
                TingkatAktivitas.SEDANG,
                StrategiTarget.dariJenis(JenisTarget.MENJAGA_BERAT)
        ));

        try {
            LocalDate tgl = LocalDate.now();
            AktivitasHarian fisik = actRepo.insert(new AktivitasFisik(
                    dummyUser.getId(), tgl, "Test Lari", 30, IntensitasOlahraga.SEDANG, dummyUser.getBeratKg(), "Uji"
            ));
            AktivitasHarian makan = actRepo.insert(new PolaMakan(
                    dummyUser.getId(), tgl, "Test Makan", 550, 30, WaktuMakan.SARAPAN, "Uji"
            ));
            actRepo.insert(new KonsumsiAir(dummyUser.getId(), tgl, "Test Air", 2000, "10:00", "Uji"));
            actRepo.insert(new WaktuIstirahat(dummyUser.getId(), tgl, "Test Tidur", 8.0, 5, "22:00 - 06:00", "Uji"));

            CatatanHarian loaded = actRepo.findByPenggunaAndTanggal(dummyUser.getId(), tgl, dummyUser.getBeratKg());
            List<AktivitasHarian> items = loaded.getDaftarAktivitas();
            assertTrue(items.size() == 4, "Harus memuat tepat 4 objek aktivitas polimorfik");

            // Uji update
            ((PolaMakan) makan).setKalori(620);
            actRepo.update(makan);

            // Uji simpanRingkasanEvaluasi & findRiwayatByPengguna
            MesinRekomendasi mesin = new MesinRekomendasi();
            CatatanHarian reloaded = actRepo.findByPenggunaAndTanggal(dummyUser.getId(), tgl, dummyUser.getBeratKg());
            RingkasanAnalisisHarian hasil = mesin.analisisHarian(dummyUser, reloaded);
            actRepo.simpanRingkasanEvaluasi(dummyUser.getId(), tgl, hasil);

            Map<LocalDate, CatatanHarian> map = actRepo.findRiwayatByPengguna(
                    dummyUser.getId(), tgl.minusDays(2), tgl, dummyUser.getBeratKg());
            assertTrue(map.size() == 3, "Rentang riwayat 3 hari harus memiliki 3 key tanggal");
            assertClose(620.0, reloaded.getTotalKaloriMasuk(), 0.01, "Update kalori makan harus tersimpan");

            // Uji delete satu aktivitas
            actRepo.delete(fisik.getId());
            CatatanHarian afterDel = actRepo.findByPenggunaAndTanggal(dummyUser.getId(), tgl, dummyUser.getBeratKg());
            assertTrue(afterDel.getDaftarAktivitas().size() == 3, "Setelah hapus harus tersisa 3 aktivitas");
        } finally {
            userRepo.delete(dummyUser.getId());
        }
    }

    private static void test13EvaluasiProteinDanKontribusi() throws Exception {
        Pengguna u = buatPenggunaSample(JenisTarget.MENURUNKAN_BERAT);
        KalkulatorKesehatan k = new KalkulatorKesehatan();
        // 70 * 1.4 = 98g target protein untuk strategi MENURUNKAN_BERAT
        assertClose(98.0, k.hitungTargetProteinGram(u), 0.1, "Target protein defisit harus 1.4x BB");

        LocalDate tgl = LocalDate.now();
        CatatanHarian catatan = new CatatanHarian(tgl);
        catatan.tambahAktivitas(new PolaMakan(1, tgl, "Menu Rendah Protein", 1500, 30, WaktuMakan.MAKAN_SIANG, ""));
        catatan.tambahAktivitas(new AktivitasFisik(1, tgl, "Jogging", 30, IntensitasOlahraga.SEDANG, u.getBeratKg(), ""));

        assertClose(30.0, catatan.getTotalProteinGram(), 0.01, "Total protein harus 30 g");
        assertTrue(catatan.getTotalSkorKontribusiPolimorfik() > 25.0,
                "Skor kontribusi polimorfik DapatDievaluasi harus > 25");

        MesinRekomendasi mesin = new MesinRekomendasi(k);
        RingkasanAnalisisHarian ringkasan = mesin.analisisHarian(u, catatan);
        assertClose(30.0, ringkasan.getTotalProteinGram(), 0.01, "Ringkasan total protein");
        assertClose(98.0, ringkasan.getTargetProteinGram(), 0.01, "Ringkasan target protein");
        boolean adaRekProtein = ringkasan.getRekomendasi().stream()
                .anyMatch(r -> "Protein".equals(r.getKategori()) && r.getPrioritas() == PrioritasRekomendasi.SEDANG);
        assertTrue(adaRekProtein, "Harus muncul rekomendasi protein rendah prioritas SEDANG");
    }

    private static void test14StatistikRiwayatEvaluasi() throws Exception {
        DatabaseConnection.initializeDatabaseIfNeeded();
        PenggunaRepository userRepo = new PenggunaRepository();
        AktivitasRepository actRepo = new AktivitasRepository();

        Pengguna dummy = userRepo.insert(new Pengguna(
                "__TEST_USER_STATS__",
                23,
                JenisKelamin.LAKI_LAKI,
                70.0,
                174.0,
                TingkatAktivitas.SEDANG,
                StrategiTarget.dariJenis(JenisTarget.MENJAGA_BERAT)
        ));

        try {
            LocalDate t1 = LocalDate.now();
            LocalDate t2 = t1.minusDays(1);
            MesinRekomendasi mesin = new MesinRekomendasi();

            CatatanHarian c1 = new CatatanHarian(t1);
            c1.tambahAktivitas(new AktivitasFisik(dummy.getId(), t1, "Lari", 35, IntensitasOlahraga.SEDANG, 70.0, ""));
            c1.tambahAktivitas(new KonsumsiAir(dummy.getId(), t1, "Air", 2500, "10:00", ""));
            c1.tambahAktivitas(new WaktuIstirahat(dummy.getId(), t1, "Tidur", 8.0, 5, "22:00 - 06:00", ""));

            CatatanHarian c2 = new CatatanHarian(t2);
            c2.tambahAktivitas(new KonsumsiAir(dummy.getId(), t2, "Air", 500, "10:00", ""));

            RingkasanAnalisisHarian h1 = mesin.analisisHarian(dummy, c1);
            RingkasanAnalisisHarian h2 = mesin.analisisHarian(dummy, c2);
            actRepo.simpanRingkasanEvaluasi(dummy.getId(), t1, h1);
            actRepo.simpanRingkasanEvaluasi(dummy.getId(), t2, h2);

            AktivitasRepository.StatistikEvaluasi stats = actRepo.getStatistikEvaluasi(dummy.getId());
            assertTrue(stats.jumlahHariTercatat() == 2, "Jumlah hari tercatat harus 2, aktual=" + stats.jumlahHariTercatat());
            int expectedMax = Math.max(h1.getSkorKesehatan(), h2.getSkorKesehatan());
            assertTrue(stats.skorTertinggi() == expectedMax, "Skor tertinggi tidak cocok");
            double expectedAvg = (h1.getSkorKesehatan() + h2.getSkorKesehatan()) / 2.0;
            assertClose(expectedAvg, stats.rataRataSkor(), 0.1, "Rata-rata skor statistik tidak cocok");
        } finally {
            userRepo.delete(dummy.getId());
        }
    }
}
