package smarthealth.model;

/**
 * Tingkat aktivitas harian beserta faktor pengali TDEE.
 */
public enum TingkatAktivitas {
    SEDENTARY("Sangat Jarang (Sedentary)", 1.2),
    RINGAN("Ringan (1-3 hari/minggu)", 1.375),
    SEDANG("Sedang (3-5 hari/minggu)", 1.55),
    AKTIF("Aktif (6-7 hari/minggu)", 1.725),
    SANGAT_AKTIF("Sangat Aktif (Atlet/Fisik Berat)", 1.9);

    private final String label;
    private final double faktorPengali;

    TingkatAktivitas(String label, double faktorPengali) {
        this.label = label;
        this.faktorPengali = faktorPengali;
    }

    public String getLabel() {
        return label;
    }

    public double getFaktorPengali() {
        return faktorPengali;
    }

    @Override
    public String toString() {
        return label;
    }
}
