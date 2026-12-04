package smarthealth.model;

import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Entitas Pengguna yang menerapkan Encapsulation dan Aggregation terhadap StrategiTarget.
 */
public class Pengguna {

    private int id;
    private String nama;
    private int usia;
    private JenisKelamin jenisKelamin;
    private double beratKg;
    private double tinggiCm;
    private TingkatAktivitas tingkatAktivitas;
    private StrategiTarget strategiTarget; // Aggregation

    public Pengguna(
            String nama,
            int usia,
            JenisKelamin jenisKelamin,
            double beratKg,
            double tinggiCm,
            TingkatAktivitas tingkatAktivitas,
            StrategiTarget strategiTarget
    ) throws DataKesehatanTidakValidException {
        this(0, nama, usia, jenisKelamin, beratKg, tinggiCm, tingkatAktivitas, strategiTarget);
    }

    public Pengguna(
            int id,
            String nama,
            int usia,
            JenisKelamin jenisKelamin,
            double beratKg,
            double tinggiCm,
            TingkatAktivitas tingkatAktivitas,
            StrategiTarget strategiTarget
    ) throws DataKesehatanTidakValidException {
        this.id = id;
        setNama(nama);
        setUsia(usia);
        setJenisKelamin(jenisKelamin);
        setBeratKg(beratKg);
        setTinggiCm(tinggiCm);
        setTingkatAktivitas(tingkatAktivitas);
        setStrategiTarget(strategiTarget);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) throws DataKesehatanTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataKesehatanTidakValidException("Nama pengguna tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) throws DataKesehatanTidakValidException {
        if (usia < 5 || usia > 120) {
            throw new DataKesehatanTidakValidException("Usia harus berada pada rentang 5 hingga 120 tahun.");
        }
        this.usia = usia;
    }

    public JenisKelamin getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(JenisKelamin jenisKelamin) throws DataKesehatanTidakValidException {
        if (jenisKelamin == null) {
            throw new DataKesehatanTidakValidException("Jenis kelamin wajib dipilih.");
        }
        this.jenisKelamin = jenisKelamin;
    }

    public double getBeratKg() {
        return beratKg;
    }

    public void setBeratKg(double beratKg) throws DataKesehatanTidakValidException {
        if (beratKg < 15 || beratKg > 300) {
            throw new DataKesehatanTidakValidException("Berat badan harus antara 15 sampai 300 kg.");
        }
        this.beratKg = beratKg;
    }

    public double getTinggiCm() {
        return tinggiCm;
    }

    public void setTinggiCm(double tinggiCm) throws DataKesehatanTidakValidException {
        if (tinggiCm < 50 || tinggiCm > 250) {
            throw new DataKesehatanTidakValidException("Tinggi badan harus antara 50 sampai 250 cm.");
        }
        this.tinggiCm = tinggiCm;
    }

    public TingkatAktivitas getTingkatAktivitas() {
        return tingkatAktivitas;
    }

    public void setTingkatAktivitas(TingkatAktivitas tingkatAktivitas) throws DataKesehatanTidakValidException {
        if (tingkatAktivitas == null) {
            throw new DataKesehatanTidakValidException("Tingkat aktivitas wajib dipilih.");
        }
        this.tingkatAktivitas = tingkatAktivitas;
    }

    public StrategiTarget getStrategiTarget() {
        return strategiTarget;
    }

    public void setStrategiTarget(StrategiTarget strategiTarget) throws DataKesehatanTidakValidException {
        if (strategiTarget == null) {
            throw new DataKesehatanTidakValidException("Strategi target kesehatan wajib dipilih.");
        }
        this.strategiTarget = strategiTarget;
    }

    @Override
    public String toString() {
        return nama + " (" + usia + " th, " + String.format("%.1f", beratKg) + " kg)";
    }
}
