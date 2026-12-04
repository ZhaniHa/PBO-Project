package smarthealth.model;

/**
 * Representasi satu item rekomendasi atau apresiasi kebiasaan sehat.
 */
public class RekomendasiKebiasaan {

    private final String kategori;
    private final PrioritasRekomendasi prioritas;
    private final String judul;
    private final String pesan;

    public RekomendasiKebiasaan(String kategori, PrioritasRekomendasi prioritas, String judul, String pesan) {
        this.kategori = kategori;
        this.prioritas = prioritas;
        this.judul = judul;
        this.pesan = pesan;
    }

    public String getKategori() {
        return kategori;
    }

    public PrioritasRekomendasi getPrioritas() {
        return prioritas;
    }

    public String getJudul() {
        return judul;
    }

    public String getPesan() {
        return pesan;
    }

    @Override
    public String toString() {
        return "[" + prioritas.getLabel() + "] " + kategori + " - " + judul + ": " + pesan;
    }
}
