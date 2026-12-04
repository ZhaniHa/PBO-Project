package smarthealth.model;

/**
 * Interface strategi target kesehatan (Abstraction + Polymorphism).
 */
public interface StrategiTarget {

    JenisTarget getJenisTarget();

    String getNamaStrategi();

    String getDeskripsiPenyesuaian();

    double hitungTargetKalori(double tdee, JenisKelamin gender);

    RekomendasiKebiasaan evaluasiKaloriHarian(double kaloriNetto, double targetKalori);

    /**
     * Factory method untuk memetakan enum JenisTarget ke implementasi StrategiTarget.
     */
    static StrategiTarget dariJenis(JenisTarget jenisTarget) {
        if (jenisTarget == null) {
            return new TargetMenjagaBerat();
        }
        return switch (jenisTarget) {
            case MENURUNKAN_BERAT -> new TargetMenurunkanBerat();
            case MENAIKKAN_BERAT -> new TargetMenaikkanBerat();
            case MENJAGA_BERAT -> new TargetMenjagaBerat();
        };
    }
}
