package smarthealth.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import smarthealth.model.CatatanHarian;
import smarthealth.model.JenisTarget;
import smarthealth.model.Pengguna;
import smarthealth.model.PrioritasRekomendasi;
import smarthealth.model.RekomendasiKebiasaan;

/**
 * Mesin evaluasi skor kesehatan harian dan generator rekomendasi kebiasaan sehat.
 */
public class MesinRekomendasi {

    private final KalkulatorKesehatan kalkulator;

    public MesinRekomendasi() {
        this.kalkulator = new KalkulatorKesehatan();
    }

    public MesinRekomendasi(KalkulatorKesehatan kalkulator) {
        this.kalkulator = kalkulator;
    }

    public RingkasanAnalisisHarian analisisHarian(Pengguna pengguna, CatatanHarian catatan) {
        double bmi = kalkulator.hitungBMI(pengguna.getBeratKg(), pengguna.getTinggiCm());
        String kategoriBmi = kalkulator.kategoriBMI(bmi);
        double bmr = kalkulator.hitungBMR(pengguna);
        double tdee = kalkulator.hitungTDEE(pengguna);
        double targetKalori = kalkulator.hitungTargetKalori(pengguna);

        double kaloriMasuk = catatan.getTotalKaloriMasuk();
        double kaloriKeluar = catatan.getTotalKaloriKeluar();
        double kaloriNetto = catatan.getKaloriNetto();
        double totalProteinGram = catatan.getTotalProteinGram();
        double targetProteinGram = kalkulator.hitungTargetProteinGram(pengguna);
        int menitOlahraga = catatan.getTotalDurasiOlahragaMenit();
        int totalAirMl = catatan.getTotalAirMl();
        int targetAirMl = kalkulator.hitungTargetAirMl(pengguna, menitOlahraga);
        double totalTidurJam = catatan.getTotalTidurJam();
        double rataKualitas = catatan.getRataRataKualitasTidur();
        double skorKontribusiAktivitas = catatan.getTotalSkorKontribusiPolimorfik();

        double skorKalori = hitungSkorKalori(kaloriMasuk, kaloriNetto, targetKalori);
        double skorFisik = Math.min(25.0, (menitOlahraga / 30.0) * 25.0);
        double skorAir = Math.min(20.0, ((double) totalAirMl / Math.max(1, targetAirMl)) * 20.0);
        double skorTidur = hitungSkorTidur(totalTidurJam, rataKualitas);

        int skorTotal = (int) Math.round(Math.max(0.0, Math.min(100.0,
                skorKalori + skorFisik + skorAir + skorTidur)));
        String statusHarian = tentukanStatusHarian(skorTotal);

        List<RekomendasiKebiasaan> rekomendasi = susunRekomendasi(
                pengguna, bmi, kategoriBmi, kaloriMasuk, kaloriNetto, targetKalori,
                totalProteinGram, targetProteinGram,
                menitOlahraga, totalAirMl, targetAirMl, totalTidurJam, rataKualitas
        );

        return new RingkasanAnalisisHarian(
                catatan.getTanggal(),
                bmi,
                kategoriBmi,
                bmr,
                tdee,
                targetKalori,
                kaloriMasuk,
                kaloriKeluar,
                kaloriNetto,
                totalProteinGram,
                targetProteinGram,
                menitOlahraga,
                totalAirMl,
                targetAirMl,
                totalTidurJam,
                rataKualitas,
                skorKontribusiAktivitas,
                skorTotal,
                statusHarian,
                rekomendasi
        );
    }

    private double hitungSkorKalori(double kaloriMasuk, double kaloriNetto, double targetKalori) {
        if (kaloriMasuk <= 0 || targetKalori <= 0) {
            return 0.0;
        }
        double deviasi = Math.abs(kaloriNetto - targetKalori) / targetKalori;
        if (deviasi <= 0.10) {
            return 35.0;
        }
        double penalti = (deviasi - 0.10) * 70.0;
        return Math.max(0.0, 35.0 - penalti);
    }

    private double hitungSkorTidur(double totalTidurJam, double rataKualitas) {
        if (totalTidurJam <= 0) {
            return 0.0;
        }
        double skorDurasi;
        if (totalTidurJam >= 7.0 && totalTidurJam <= 9.0) {
            skorDurasi = 15.0;
        } else {
            double selisih = (totalTidurJam < 7.0) ? (7.0 - totalTidurJam) : (totalTidurJam - 9.0);
            skorDurasi = Math.max(2.0, 15.0 - selisih * 4.0);
        }
        double skorKualitas = (rataKualitas > 0) ? (rataKualitas / 5.0) * 5.0 : 0.0;
        return Math.min(20.0, skorDurasi + skorKualitas);
    }

    private String tentukanStatusHarian(int skor) {
        if (skor >= 85) {
            return "Sangat Sehat";
        }
        if (skor >= 65) {
            return "Cukup Baik";
        }
        if (skor >= 45) {
            return "Perlu Perbaikan";
        }
        return "Kurang Sehat";
    }

    private List<RekomendasiKebiasaan> susunRekomendasi(
            Pengguna pengguna,
            double bmi,
            String kategoriBmi,
            double kaloriMasuk,
            double kaloriNetto,
            double targetKalori,
            double totalProteinGram,
            double targetProteinGram,
            int menitOlahraga,
            int totalAirMl,
            int targetAirMl,
            double totalTidurJam,
            double rataKualitas
    ) {
        List<RekomendasiKebiasaan> list = new ArrayList<>();

        // 1. Evaluasi kalori secara polimorfik melalui StrategiTarget pengguna
        list.add(pengguna.getStrategiTarget().evaluasiKaloriHarian(kaloriNetto, targetKalori));

        // 1b. Evaluasi kecukupan protein harian jika sudah ada asupan makan
        if (kaloriMasuk > 0 && targetProteinGram > 0) {
            if (totalProteinGram < targetProteinGram * 0.65) {
                list.add(new RekomendasiKebiasaan(
                        "Protein",
                        PrioritasRekomendasi.SEDANG,
                        "Asupan protein masih rendah",
                        String.format("Total protein baru %.0f g dari target %.0f g. Tambahkan telur, ikan, dada ayam, atau tempe.",
                                totalProteinGram, targetProteinGram)
                ));
            } else if (totalProteinGram >= targetProteinGram) {
                list.add(new RekomendasiKebiasaan(
                        "Protein",
                        PrioritasRekomendasi.APRESIASI,
                        "Target protein harian tercapai",
                        String.format("Asupan protein %.0f g sudah memenuhi target harian %.0f g untuk pemeliharaan otot.",
                                totalProteinGram, targetProteinGram)
                ));
            }
        }

        // 2. Evaluasi aktivitas fisik (target minimal 30 menit/hari)
        if (menitOlahraga == 0) {
            list.add(new RekomendasiKebiasaan(
                    "Aktivitas Fisik",
                    PrioritasRekomendasi.TINGGI,
                    "Belum Ada Aktivitas Fisik",
                    "Luangkan minimal 30 menit jalan cepat, bersepeda, atau peregangan untuk menjaga kebugaran jantung."
            ));
        } else if (menitOlahraga < 30) {
            list.add(new RekomendasiKebiasaan(
                    "Aktivitas Fisik",
                    PrioritasRekomendasi.SEDANG,
                    "Durasi Olahraga Perlu Ditambah",
                    String.format("Anda baru berolahraga %d menit hari ini. Tambahkan %d menit lagi untuk mencapai target 30 menit/hari.",
                            menitOlahraga, 30 - menitOlahraga)
            ));
        } else {
            list.add(new RekomendasiKebiasaan(
                    "Aktivitas Fisik",
                    PrioritasRekomendasi.APRESIASI,
                    "Target Olahraga Harian Terpenuhi",
                    String.format("Luar biasa! Total aktivitas fisik hari ini %d menit sudah melampaui anjuran harian 30 menit.",
                            menitOlahraga)
            ));
        }

        // 3. Evaluasi hidrasi
        if (totalAirMl < targetAirMl * 0.6) {
            list.add(new RekomendasiKebiasaan(
                    "Hidrasi",
                    PrioritasRekomendasi.TINGGI,
                    "Asupan Air Masih Kurang",
                    String.format("Konsumsi air baru %d ml dari target %d ml. Segera minum 1-2 gelas air putih agar tidak dehidrasi.",
                            totalAirMl, targetAirMl)
            ));
        } else if (totalAirMl < targetAirMl) {
            list.add(new RekomendasiKebiasaan(
                    "Hidrasi",
                    PrioritasRekomendasi.SEDANG,
                    "Sedikit Lagi Capai Target Hidrasi",
                    String.format("Konsumsi air sudah %d ml. Tambahkan %d ml lagi untuk memenuhi target harian %d ml.",
                            totalAirMl, targetAirMl - totalAirMl, targetAirMl)
            ));
        } else {
            list.add(new RekomendasiKebiasaan(
                    "Hidrasi",
                    PrioritasRekomendasi.APRESIASI,
                    "Hidrasi Harian Terpenuhi",
                    String.format("Bagus! Asupan air %d ml sudah memenuhi target harian (%d ml).",
                            totalAirMl, targetAirMl)
            ));
        }

        // 4. Evaluasi tidur & istirahat
        if (totalTidurJam == 0) {
            list.add(new RekomendasiKebiasaan(
                    "Istirahat",
                    PrioritasRekomendasi.TINGGI,
                    "Belum Ada Catatan Istirahat",
                    "Catat waktu tidur Anda untuk memantau pemulihan tubuh (ideal 7-9 jam per hari)."
            ));
        } else if (totalTidurJam < 7.0) {
            list.add(new RekomendasiKebiasaan(
                    "Istirahat",
                    PrioritasRekomendasi.TINGGI,
                    "Kurang Tidur",
                    String.format("Durasi tidur baru %.1f jam. Usahakan tidur 7-9 jam malam ini dan kurangi paparan layar sebelum tidur.",
                            totalTidurJam)
            ));
        } else if (totalTidurJam > 9.5) {
            list.add(new RekomendasiKebiasaan(
                    "Istirahat",
                    PrioritasRekomendasi.RENDAH,
                    "Durasi Tidur Berlebih",
                    String.format("Total tidur %.1f jam melebihi rentang optimal 7-9 jam. Pertahankan jam bangun yang konsisten.",
                            totalTidurJam)
            ));
        } else if (rataKualitas > 0 && rataKualitas < 3.0) {
            list.add(new RekomendasiKebiasaan(
                    "Istirahat",
                    PrioritasRekomendasi.SEDANG,
                    "Kualitas Tidur Kurang Optimal",
                    String.format("Durasi tidur cukup (%.1f jam), namun kualitas rata-rata %.1f/5. Hindari kafein pada sore/malam hari.",
                            totalTidurJam, rataKualitas)
            ));
        } else {
            list.add(new RekomendasiKebiasaan(
                    "Istirahat",
                    PrioritasRekomendasi.APRESIASI,
                    "Pola Istirahat Optimal",
                    String.format("Durasi tidur %.1f jam dengan kualitas %.1f/5 mendukung pemulihan metabolisme secara optimal.",
                            totalTidurJam, rataKualitas)
            ));
        }

        // 5. Evaluasi keselarasan BMI dengan target pengguna
        JenisTarget jenisTarget = pengguna.getStrategiTarget().getJenisTarget();
        if (bmi >= 25.0 && jenisTarget == JenisTarget.MENAIKKAN_BERAT) {
            list.add(new RekomendasiKebiasaan(
                    "Profil BMI",
                    PrioritasRekomendasi.SEDANG,
                    "Evaluasi Target Terhadap BMI",
                    String.format("BMI Anda %.1f (%s). Pertimbangkan mengganti strategi ke Menjaga atau Menurunkan Berat Badan.",
                            bmi, kategoriBmi)
            ));
        } else if (bmi < 18.5 && jenisTarget == JenisTarget.MENURUNKAN_BERAT) {
            list.add(new RekomendasiKebiasaan(
                    "Profil BMI",
                    PrioritasRekomendasi.TINGGI,
                    "Peringatan Target pada BMI Kurus",
                    String.format("BMI Anda %.1f (%s). Tidak disarankan defisit kalori; pertimbangkan target Menaikkan Berat Badan.",
                            bmi, kategoriBmi)
            ));
        } else {
            list.add(new RekomendasiKebiasaan(
                    "Profil BMI",
                    PrioritasRekomendasi.RENDAH,
                    "Status BMI: " + kategoriBmi,
                    String.format("BMI saat ini %.1f (%s). Teruskan konsistensi pola makan, hidrasi, dan aktivitas fisik.",
                            bmi, kategoriBmi)
            ));
        }

        list.sort(Comparator.comparingInt(r -> r.getPrioritas().getUrutan()));
        return list;
    }
}
