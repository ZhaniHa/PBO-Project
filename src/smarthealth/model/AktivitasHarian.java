package smarthealth.model;

import java.time.LocalDate;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Kelas abstrak induk untuk seluruh catatan aktivitas gaya hidup harian.
 */
public abstract class AktivitasHarian implements DapatDievaluasi {

    private int id;
    private int penggunaId;
    private LocalDate tanggal;
    private String judul;
    private String catatan;

    protected AktivitasHarian(int penggunaId, LocalDate tanggal, String judul, String catatan)
            throws DataKesehatanTidakValidException {
        this(0, penggunaId, tanggal, judul, catatan);
    }

    protected AktivitasHarian(int id, int penggunaId, LocalDate tanggal, String judul, String catatan)
            throws DataKesehatanTidakValidException {
        this.id = id;
        this.penggunaId = penggunaId;
        setTanggal(tanggal);
        setJudul(judul);
        setCatatan(catatan);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPenggunaId() {
        return penggunaId;
    }

    public void setPenggunaId(int penggunaId) throws DataKesehatanTidakValidException {
        if (penggunaId <= 0) {
            throw new DataKesehatanTidakValidException("ID pengguna tidak valid.");
        }
        this.penggunaId = penggunaId;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) throws DataKesehatanTidakValidException {
        if (tanggal == null) {
            throw new DataKesehatanTidakValidException("Tanggal aktivitas tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) throws DataKesehatanTidakValidException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new DataKesehatanTidakValidException("Nama/judul aktivitas tidak boleh kosong.");
        }
        this.judul = judul.trim();
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null) ? "" : catatan.trim();
    }

    public abstract String getJenisKode();

    public abstract String getLabelJenis();

    /**
     * Dampak kalori: positif untuk asupan makan, negatif untuk aktivitas fisik, 0 untuk air & tidur.
     */
    public abstract double hitungDampakKalori();

    public abstract double getNilaiUtama();

    public abstract double getNilaiSekunder();

    public abstract String getKeteranganDb();
}
