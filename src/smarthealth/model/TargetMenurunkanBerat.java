package smarthealth.model;

/**
 * Strategi defisit kalori aman (-500 kkal dengan batas minimum harian).
 */
public class TargetMenurunkanBerat implements StrategiTarget {

    private static final double DEFISIT_KALORI = 500.0;
    private static final double BATAS_AMAN_LAKI = 1500.0;
    private static final double BATAS_AMAN_PEREMPUAN = 1200.0;

    @Override
    public JenisTarget getJenisTarget() {
        return JenisTarget.MENURUNKAN_BERAT;
    }

    @Override
    public String getNamaStrategi() {
        return "Menurunkan Berat Badan (Defisit Aman)";
    }

    @Override
    public String getDeskripsiPenyesuaian() {
        return "Defisit 500 kkal dari TDEE (batas aman minimal 1500 kkal pria / 1200 kkal wanita)";
    }

    @Override
    public double hitungTargetKalori(double tdee, JenisKelamin gender) {
        double batasAman = (gender == JenisKelamin.LAKI_LAKI) ? BATAS_AMAN_LAKI : BATAS_AMAN_PEREMPUAN;
        return Math.max(batasAman, tdee - DEFISIT_KALORI);
    }

    @Override
    public RekomendasiKebiasaan evaluasiKaloriHarian(double kaloriNetto, double targetKalori) {
        double selisih = kaloriNetto - targetKalori;
        if (kaloriNetto <= 0) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.TINGGI,
                    "Belum Ada Asupan Makan Tercatat",
                    "Catat pola makan hari ini agar pemantauan defisit kalori target ("
                            + Math.round(targetKalori) + " kkal) akurat."
            );
        }
        if (selisih > 200) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.TINGGI,
                    "Melebihi Batas Defisit Kalori",
                    String.format("Kalori netto %.0f kkal melebihi target %.0f kkal. Kurangi camilan manis atau tambah aktivitas kardio ringan.",
                            kaloriNetto, targetKalori)
            );
        }
        if (kaloriNetto < targetKalori - 400) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.SEDANG,
                    "Asupan Kalori Terlalu Rendah",
                    String.format("Kalori netto %.0f kkal terlalu jauh di bawah target %.0f kkal. Pastikan kebutuhan protein dan nutrisi tetap terpenuhi.",
                            kaloriNetto, targetKalori)
            );
        }
        return new RekomendasiKebiasaan(
                "Kalori",
                PrioritasRekomendasi.APRESIASI,
                "Defisit Kalori Terkendali",
                String.format("Kalori netto %.0f kkal sudah selaras dengan target penurunan berat (%.0f kkal).",
                        kaloriNetto, targetKalori)
        );
    }

    @Override
    public String toString() {
        return getNamaStrategi();
    }
}
