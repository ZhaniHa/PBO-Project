package smarthealth.model;

/**
 * Tingkat urgensi atau apresiasi pada rekomendasi kebiasaan sehat.
 */
public enum PrioritasRekomendasi {
    TINGGI("Prioritas Tinggi", 1),
    SEDANG("Prioritas Sedang", 2),
    RENDAH("Saran Tambahan", 3),
    APRESIASI("Apresiasi", 4);

    private final String label;
    private final int urutan;

    PrioritasRekomendasi(String label, int urutan) {
        this.label = label;
        this.urutan = urutan;
    }

    public String getLabel() {
        return label;
    }

    public int getUrutan() {
        return urutan;
    }

    @Override
    public String toString() {
        return label;
    }
}
