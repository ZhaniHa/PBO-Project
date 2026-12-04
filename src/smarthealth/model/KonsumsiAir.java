package smarthealth.model;

import java.time.LocalDate;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Representasi catatan konsumsi air putih harian.
 */
public class KonsumsiAir extends AktivitasHarian {

    private int volumeMl;
    private String waktuKonsumsi;

    public KonsumsiAir(
            int penggunaId,
            LocalDate tanggal,
            String judul,
            int volumeMl,
            String waktuKonsumsi,
            String catatan
    ) throws DataKesehatanTidakValidException {
        this(0, penggunaId, tanggal, judul, volumeMl, waktuKonsumsi, catatan);
    }

    public KonsumsiAir(
            int id,
            int penggunaId,
            LocalDate tanggal,
            String judul,
            int volumeMl,
            String waktuKonsumsi,
            String catatan
    ) throws DataKesehatanTidakValidException {
        super(id, penggunaId, tanggal, judul, catatan);
        setVolumeMl(volumeMl);
        setWaktuKonsumsi(waktuKonsumsi);
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) throws DataKesehatanTidakValidException {
        if (volumeMl < 10 || volumeMl > 5000) {
            throw new DataKesehatanTidakValidException("Volume konsumsi air harus antara 10 sampai 5000 ml.");
        }
        this.volumeMl = volumeMl;
    }

    public String getWaktuKonsumsi() {
        return waktuKonsumsi;
    }

    public void setWaktuKonsumsi(String waktuKonsumsi) throws DataKesehatanTidakValidException {
        if (waktuKonsumsi == null || waktuKonsumsi.trim().isEmpty()) {
            throw new DataKesehatanTidakValidException("Waktu konsumsi air tidak boleh kosong.");
        }
        this.waktuKonsumsi = waktuKonsumsi.trim();
    }

    @Override
    public String getJenisKode() {
        return "AIR";
    }

    @Override
    public String getLabelJenis() {
        return "Konsumsi Air";
    }

    @Override
    public double hitungDampakKalori() {
        return 0.0;
    }

    @Override
    public double getNilaiUtama() {
        return volumeMl;
    }

    @Override
    public double getNilaiSekunder() {
        return 0;
    }

    @Override
    public String getKeteranganDb() {
        return waktuKonsumsi;
    }

    @Override
    public double hitungSkorKontribusi() {
        return Math.min(20.0, (volumeMl / 2000.0) * 20.0);
    }

    @Override
    public String getRingkasanDetail() {
        return String.format("%d ml | Pukul %s", volumeMl, waktuKonsumsi);
    }
}
