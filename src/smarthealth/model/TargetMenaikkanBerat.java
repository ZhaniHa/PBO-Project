package smarthealth.model;

/**
 * Strategi surplus kalori sehat (+400 kkal di atas TDEE).
 */
public class TargetMenaikkanBerat implements StrategiTarget {

    private static final double SURPLUS_KALORI = 400.0;

    @Override
    public JenisTarget getJenisTarget() {
        return JenisTarget.MENAIKKAN_BERAT;
    }

    @Override
    public String getNamaStrategi() {
        return "Menaikkan Berat Badan (Surplus Sehat)";
    }

    @Override
    public String getDeskripsiPenyesuaian() {
        return "Surplus +400 kkal di atas TDEE untuk peningkatan massa tubuh secara sehat";
    }

    @Override
    public double hitungTargetKalori(double tdee, JenisKelamin gender) {
        return tdee + SURPLUS_KALORI;
    }

    @Override
    public RekomendasiKebiasaan evaluasiKaloriHarian(double kaloriNetto, double targetKalori) {
        if (kaloriNetto < targetKalori - 250) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.TINGGI,
                    "Asupan Surplus Belum Tercapai",
                    String.format("Kalori netto %.0f kkal masih di bawah target surplus %.0f kkal. Tambahkan makanan padat gizi dan protein.",
                            kaloriNetto, targetKalori)
            );
        }
        if (kaloriNetto > targetKalori + 350) {
            return new RekomendasiKebiasaan(
                    "Kalori",
                    PrioritasRekomendasi.RENDAH,
                    "Surplus Terlalu Tinggi",
                    String.format("Kalori netto %.0f kkal jauh melampaui target %.0f kkal. Jaga komposisi protein agar kenaikan tetap sehat.",
                            kaloriNetto, targetKalori)
            );
        }
        return new RekomendasiKebiasaan(
                "Kalori",
                PrioritasRekomendasi.APRESIASI,
                "Target Surplus Kalori Tercapai",
                String.format("Kalori netto %.0f kkal sesuai dengan target surplus sehat (%.0f kkal).",
                        kaloriNetto, targetKalori)
        );
    }

    @Override
    public String toString() {
        return getNamaStrategi();
    }
}
