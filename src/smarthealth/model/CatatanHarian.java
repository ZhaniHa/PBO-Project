package smarthealth.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import smarthealth.exception.DataKesehatanTidakValidException;

/**
 * Mengelola kumpulan AktivitasHarian pada satu tanggal tertentu (Composition).
 */
public class CatatanHarian {

    private final LocalDate tanggal;
    private final List<AktivitasHarian> daftarAktivitas;

    public CatatanHarian(LocalDate tanggal) throws DataKesehatanTidakValidException {
        if (tanggal == null) {
            throw new DataKesehatanTidakValidException("Tanggal catatan harian tidak boleh kosong.");
        }
        this.tanggal = tanggal;
        this.daftarAktivitas = new ArrayList<>();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void tambahAktivitas(AktivitasHarian aktivitas) throws DataKesehatanTidakValidException {
        if (aktivitas == null) {
            throw new DataKesehatanTidakValidException("Objek aktivitas tidak boleh null.");
        }
        daftarAktivitas.add(aktivitas);
    }

    public boolean hapusAktivitas(int aktivitasId) {
        return daftarAktivitas.removeIf(a -> a.getId() == aktivitasId);
    }

    public List<AktivitasHarian> getDaftarAktivitas() {
        return Collections.unmodifiableList(daftarAktivitas);
    }

    public List<AktivitasHarian> getAktivitasByJenis(String jenisKode) {
        if (jenisKode == null || jenisKode.isEmpty() || "SEMUA".equalsIgnoreCase(jenisKode)) {
            return getDaftarAktivitas();
        }
        List<AktivitasHarian> hasil = new ArrayList<>();
        for (AktivitasHarian a : daftarAktivitas) {
            if (jenisKode.equalsIgnoreCase(a.getJenisKode())) {
                hasil.add(a);
            }
        }
        return hasil;
    }

    public double getTotalKaloriMasuk() {
        double total = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            double dampak = a.hitungDampakKalori();
            if (dampak > 0) {
                total += dampak;
            }
        }
        return total;
    }

    public double getTotalKaloriKeluar() {
        double total = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            double dampak = a.hitungDampakKalori();
            if (dampak < 0) {
                total += Math.abs(dampak);
            }
        }
        return total;
    }

    public double getKaloriNetto() {
        double netto = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            netto += a.hitungDampakKalori();
        }
        return netto;
    }

    public int getTotalDurasiOlahragaMenit() {
        int total = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            if (a instanceof AktivitasFisik fisik) {
                total += fisik.getDurasiMenit();
            }
        }
        return total;
    }

    public int getTotalAirMl() {
        int total = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            if (a instanceof KonsumsiAir air) {
                total += air.getVolumeMl();
            }
        }
        return total;
    }

    public double getTotalTidurJam() {
        double total = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            if (a instanceof WaktuIstirahat tidur) {
                total += tidur.getDurasiJam();
            }
        }
        return total;
    }

    public double getRataRataKualitasTidur() {
        int count = 0;
        int sum = 0;
        for (AktivitasHarian a : daftarAktivitas) {
            if (a instanceof WaktuIstirahat tidur) {
                sum += tidur.getKualitasTidur();
                count++;
            }
        }
        return count == 0 ? 0.0 : (double) sum / count;
    }

    public double getTotalProteinGram() {
        double total = 0.0;
        for (AktivitasHarian a : daftarAktivitas) {
            if (a instanceof PolaMakan makan) {
                total += makan.getProteinGram();
            }
        }
        return total;
    }

    /**
     * Menghitung akumulasi skor kontribusi secara polimorfik melalui kontrak DapatDievaluasi.
     */
    public double getTotalSkorKontribusiPolimorfik() {
        double total = 0.0;
        for (AktivitasHarian a : daftarAktivitas) {
            total += a.hitungSkorKontribusi();
        }
        return total;
    }
}
