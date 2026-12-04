package smarthealth.model;

/**
 * Kategori waktu makan harian.
 */
public enum WaktuMakan {
    SARAPAN("Sarapan"),
    MAKAN_SIANG("Makan Siang"),
    MAKAN_MALAM("Makan Malam"),
    CAMILAN("Camilan");

    private final String label;

    WaktuMakan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
