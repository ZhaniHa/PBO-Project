package smarthealth.model;

import java.time.LocalDate;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Representasi catatan waktu istirahat dan kualitas tidur harian.
 */
public class WaktuIstirahat extends AktivitasHarian {

    private double durasiJam;
    private int kualitasTidur;
    private String rentangWaktu;

    public WaktuIstirahat(
            int penggunaId,
            LocalDate tanggal,
            String judul,
            double durasiJam,
            int kualitasTidur,
            String rentangWaktu,
            String catatan
    ) throws DataKesehatanTidakValidException {
        this(0, penggunaId, tanggal, judul, durasiJam, kualitasTidur, rentangWaktu, catatan);
    }

    public WaktuIstirahat(
            int id,
            int penggunaId,
            LocalDate tanggal,
            String judul,
            double durasiJam,
            int kualitasTidur,
            String rentangWaktu,
            String catatan
    ) throws DataKesehatanTidakValidException {
        super(id, penggunaId, tanggal, judul, catatan);
        setDurasiJam(durasiJam);
        setKualitasTidur(kualitasTidur);
        setRentangWaktu(rentangWaktu);
    }

    public double getDurasiJam() {
        return durasiJam;
    }

    public void setDurasiJam(double durasiJam) throws DataKesehatanTidakValidException {
        if (durasiJam < 0.5 || durasiJam > 24.0) {
            throw new DataKesehatanTidakValidException("Durasi istirahat harus antara 0.5 sampai 24.0 jam.");
        }
        this.durasiJam = durasiJam;
    }

    public int getKualitasTidur() {
        return kualitasTidur;
    }

    public void setKualitasTidur(int kualitasTidur) throws DataKesehatanTidakValidException {
        if (kualitasTidur < 1 || kualitasTidur > 5) {
            throw new DataKesehatanTidakValidException("Kualitas tidur harus berada pada skala 1 sampai 5.");
        }
        this.kualitasTidur = kualitasTidur;
    }

    public String getRentangWaktu() {
        return rentangWaktu;
    }

    public void setRentangWaktu(String rentangWaktu) throws DataKesehatanTidakValidException {
        if (rentangWaktu == null || rentangWaktu.trim().isEmpty()) {
            throw new DataKesehatanTidakValidException("Rentang waktu tidur tidak boleh kosong.");
        }
        this.rentangWaktu = rentangWaktu.trim();
    }

    @Override
    public String getJenisKode() {
        return "ISTIRAHAT";
    }

    @Override
    public String getLabelJenis() {
        return "Waktu Istirahat";
    }

    @Override
    public double hitungDampakKalori() {
        return 0.0;
    }

    @Override
    public double getNilaiUtama() {
        return durasiJam;
    }

    @Override
    public double getNilaiSekunder() {
        return kualitasTidur;
    }

    @Override
    public String getKeteranganDb() {
        return rentangWaktu;
    }

    @Override
    public double hitungSkorKontribusi() {
        double skorDurasi = (durasiJam >= 7.0 && durasiJam <= 9.0) ? 14.0 : Math.max(0.0, 14.0 - Math.abs(8.0 - durasiJam) * 3.0);
        double skorKualitas = (kualitasTidur / 5.0) * 6.0;
        return Math.min(20.0, skorDurasi + skorKualitas);
    }

    @Override
    public String getRingkasanDetail() {
        return String.format("%.1f jam | Kualitas %d/5 | %s", durasiJam, kualitasTidur, rentangWaktu);
    }
}
