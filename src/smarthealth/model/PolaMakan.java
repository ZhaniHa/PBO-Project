package smarthealth.model;

import java.time.LocalDate;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Representasi catatan pola makan dan asupan kalori/protein harian.
 */
public class PolaMakan extends AktivitasHarian {

    private double kalori;
    private double proteinGram;
    private WaktuMakan waktuMakan;

    public PolaMakan(
            int penggunaId,
            LocalDate tanggal,
            String judul,
            double kalori,
            double proteinGram,
            WaktuMakan waktuMakan,
            String catatan
    ) throws DataKesehatanTidakValidException {
        this(0, penggunaId, tanggal, judul, kalori, proteinGram, waktuMakan, catatan);
    }

    public PolaMakan(
            int id,
            int penggunaId,
            LocalDate tanggal,
            String judul,
            double kalori,
            double proteinGram,
            WaktuMakan waktuMakan,
            String catatan
    ) throws DataKesehatanTidakValidException {
        super(id, penggunaId, tanggal, judul, catatan);
        setKalori(kalori);
        setProteinGram(proteinGram);
        setWaktuMakan(waktuMakan);
    }

    public double getKalori() {
        return kalori;
    }

    public void setKalori(double kalori) throws DataKesehatanTidakValidException {
        if (kalori < 1 || kalori > 5000) {
            throw new DataKesehatanTidakValidException("Kalori makanan harus antara 1 sampai 5000 kkal.");
        }
        this.kalori = kalori;
    }

    public double getProteinGram() {
        return proteinGram;
    }

    public void setProteinGram(double proteinGram) throws DataKesehatanTidakValidException {
        if (proteinGram < 0 || proteinGram > 300) {
            throw new DataKesehatanTidakValidException("Protein harus antara 0 sampai 300 gram.");
        }
        this.proteinGram = proteinGram;
    }

    public WaktuMakan getWaktuMakan() {
        return waktuMakan;
    }

    public void setWaktuMakan(WaktuMakan waktuMakan) throws DataKesehatanTidakValidException {
        if (waktuMakan == null) {
            throw new DataKesehatanTidakValidException("Waktu makan wajib dipilih.");
        }
        this.waktuMakan = waktuMakan;
    }

    @Override
    public String getJenisKode() {
        return "MAKAN";
    }

    @Override
    public String getLabelJenis() {
        return "Pola Makan";
    }

    @Override
    public double hitungDampakKalori() {
        return kalori;
    }

    @Override
    public double getNilaiUtama() {
        return kalori;
    }

    @Override
    public double getNilaiSekunder() {
        return proteinGram;
    }

    @Override
    public String getKeteranganDb() {
        return waktuMakan.name();
    }

    @Override
    public double hitungSkorKontribusi() {
        double basis = 10.0;
        if (proteinGram >= 20) {
            basis += 10.0;
        }
        if (kalori <= 900) {
            basis += 5.0;
        }
        return basis;
    }

    @Override
    public String getRingkasanDetail() {
        return String.format("%s | %.0f kkal | Protein %.1f g",
                waktuMakan.getLabel(), kalori, proteinGram);
    }
}
