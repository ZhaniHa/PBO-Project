package smarthealth.model;

import java.time.LocalDate;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Representasi aktivitas fisik / olahraga yang membakar kalori.
 */
public class AktivitasFisik extends AktivitasHarian {

    private int durasiMenit;
    private IntensitasOlahraga intensitas;
    private double beratReferensiKg;

    public AktivitasFisik(
            int penggunaId,
            LocalDate tanggal,
            String judul,
            int durasiMenit,
            IntensitasOlahraga intensitas,
            double beratReferensiKg,
            String catatan
    ) throws DataKesehatanTidakValidException {
        this(0, penggunaId, tanggal, judul, durasiMenit, intensitas, beratReferensiKg, catatan);
    }

    public AktivitasFisik(
            int id,
            int penggunaId,
            LocalDate tanggal,
            String judul,
            int durasiMenit,
            IntensitasOlahraga intensitas,
            double beratReferensiKg,
            String catatan
    ) throws DataKesehatanTidakValidException {
        super(id, penggunaId, tanggal, judul, catatan);
        setDurasiMenit(durasiMenit);
        setIntensitas(intensitas);
        setBeratReferensiKg(beratReferensiKg);
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) throws DataKesehatanTidakValidException {
        if (durasiMenit < 1 || durasiMenit > 600) {
            throw new DataKesehatanTidakValidException("Durasi olahraga harus antara 1 sampai 600 menit.");
        }
        this.durasiMenit = durasiMenit;
    }

    public IntensitasOlahraga getIntensitas() {
        return intensitas;
    }

    public void setIntensitas(IntensitasOlahraga intensitas) throws DataKesehatanTidakValidException {
        if (intensitas == null) {
            throw new DataKesehatanTidakValidException("Intensitas olahraga wajib dipilih.");
        }
        this.intensitas = intensitas;
    }

    public double getBeratReferensiKg() {
        return beratReferensiKg;
    }

    public void setBeratReferensiKg(double beratReferensiKg) throws DataKesehatanTidakValidException {
        if (beratReferensiKg <= 0) {
            throw new DataKesehatanTidakValidException("Berat badan referensi harus lebih dari 0 kg.");
        }
        this.beratReferensiKg = beratReferensiKg;
    }

    public double hitungKaloriTerbakar() {
        return intensitas.getNilaiMet() * 3.5 * beratReferensiKg / 200.0 * durasiMenit;
    }

    @Override
    public String getJenisKode() {
        return "FISIK";
    }

    @Override
    public String getLabelJenis() {
        return "Aktivitas Fisik";
    }

    @Override
    public double hitungDampakKalori() {
        return -hitungKaloriTerbakar();
    }

    @Override
    public double getNilaiUtama() {
        return durasiMenit;
    }

    @Override
    public double getNilaiSekunder() {
        return 0;
    }

    @Override
    public String getKeteranganDb() {
        return intensitas.name();
    }

    @Override
    public double hitungSkorKontribusi() {
        return Math.min(25.0, (durasiMenit / 30.0) * 25.0);
    }

    @Override
    public String getRingkasanDetail() {
        return String.format("%d menit | Intensitas %s | Bakar %.0f kkal",
                durasiMenit, intensitas.name(), hitungKaloriTerbakar());
    }
}
