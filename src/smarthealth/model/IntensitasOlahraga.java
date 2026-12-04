package smarthealth.model;

/**
 * Intensitas aktivitas fisik beserta nilai MET (Metabolic Equivalent of Task).
 */
public enum IntensitasOlahraga {
    RINGAN("Ringan (Jalan santai, peregangan)", 4.0),
    SEDANG("Sedang (Jogging, bersepeda santai)", 7.0),
    BERAT("Berat (Lari cepat, HIIT, basket)", 10.0);

    private final String label;
    private final double nilaiMet;

    IntensitasOlahraga(String label, double nilaiMet) {
        this.label = label;
        this.nilaiMet = nilaiMet;
    }

    public String getLabel() {
        return label;
    }

    public double getNilaiMet() {
        return nilaiMet;
    }

    @Override
    public String toString() {
        return label;
    }
}
