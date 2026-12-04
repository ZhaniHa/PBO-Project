package smarthealth.model;

/**
 * Strategi menjaga berat badan dengan mempertahankan keseimbangan TDEE.
 */
public class TargetMenjagaBerat implements StrategiTarget {

    private static final double TOLERANSI_KALORI = 150.0;

    @Override
    public JenisTarget getJenisTarget() {
        return JenisTarget.MENJAGA_BERAT;
    }

    @Override
    public String getNamaStrategi() {
        return "Menjaga Berat Badan (Seimbang)";
    }

    @Override
    public String getDeskripsiPenyesuaian() {
        return "Mempertahankan kalori netto mendekati TDEE (toleransi ±150 kkal)";
    }

    @Override
    public double hitungTargetKalori(double tdee, JenisKelamin gender) {
        return Math.max(1200.0, tdee);
    }

    @Override
    public RekomendasiKebiasaan evaluasiKaloriHarian(double kaloriNetto, double targetKalori) {
        if (kaloriNetto <= 0) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.TINGGI,
                    "Data Asupan Harian Belum Lengkap",
                    "Tambahkan catatan makan hari ini untuk mengevaluasi keseimbangan kalori terhadap target "
                            + Math.round(targetKalori) + " kkal."
            );
        }
        double selisih = kaloriNetto - targetKalori;
        if (Math.abs(selisih) <= TOLERANSI_KALORI) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.APRESIASI,
                    "Keseimbangan Kalori Ideal",
                    String.format("Kalori netto %.0f kkal berada tepat dalam rentang seimbang (target %.0f kkal).",
                            kaloriNetto, targetKalori)
            );
        }
        if (selisih > TOLERANSI_KALORI) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.SEDANG,
                    "Sedikit Surplus Kalori",
                    String.format("Kalori netto %.0f kkal lebih tinggi %.0f kkal dari target. Seimbangkan dengan jalan kaki atau porsi makan malam lebih ringan.",
                            kaloriNetto, selisih)
            );
        }
        return new RekomendasiKebiasaan(
                "Kalori",
                PrioritasRekomendasi.SEDANG,
                "Asupan di Bawah Kebutuhan Harian",
                String.format("Kalori netto %.0f kkal masih kurang %.0f kkal dari target. Tambahkan camilan bergizi seperti buah atau kacang.",
                        kaloriNetto, Math.abs(selisih))
        );
    }

    @Override
    public String toString() {
        return getNamaStrategi();
    }
}
