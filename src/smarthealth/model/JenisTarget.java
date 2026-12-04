package smarthealth.model;

/**
 * Pilihan target kesehatan pengguna.
 */
public enum JenisTarget {
    MENURUNKAN_BERAT("Menurunkan Berat Badan"),
    MENJAGA_BERAT("Menjaga Berat Badan"),
    MENAIKKAN_BERAT("Menaikkan Berat Badan");

    private final String label;

    JenisTarget(String label) {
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
