package smarthealth.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import smarthealth.model.RekomendasiKebiasaan;

/**
 * DTO hasil evaluasi komprehensif kesehatan pengguna dalam satu hari.
 */
public class RingkasanAnalisisHarian {

    private final LocalDate tanggal;
    private final double bmi;
    private final String kategoriBmi;
    private final double bmr;
    private final double tdee;
    private final double targetKalori;
    private final double kaloriMasuk;
    private final double kaloriKeluar;
    private final double kaloriNetto;
    private final double totalProteinGram;
    private final double targetProteinGram;
    private final int menitOlahraga;
    private final int totalAirMl;
    private final int targetAirMl;
    private final double totalTidurJam;
    private final double rataKualitasTidur;
    private final double skorKontribusiAktivitas;
    private final int skorKesehatan;
    private final String statusHarian;
    private final List<RekomendasiKebiasaan> rekomendasi;

    public RingkasanAnalisisHarian(
            LocalDate tanggal,
            double bmi,
            String kategoriBmi,
            double bmr,
            double tdee,
            double targetKalori,
            double kaloriMasuk,
            double kaloriKeluar,
            double kaloriNetto,
            double totalProteinGram,
            double targetProteinGram,
            int menitOlahraga,
            int totalAirMl,
            int targetAirMl,
            double totalTidurJam,
            double rataKualitasTidur,
            double skorKontribusiAktivitas,
            int skorKesehatan,
            String statusHarian,
            List<RekomendasiKebiasaan> rekomendasi
    ) {
        this.tanggal = tanggal;
        this.bmi = bmi;
        this.kategoriBmi = kategoriBmi;
        this.bmr = bmr;
        this.tdee = tdee;
        this.targetKalori = targetKalori;
        this.kaloriMasuk = kaloriMasuk;
        this.kaloriKeluar = kaloriKeluar;
        this.kaloriNetto = kaloriNetto;
        this.totalProteinGram = totalProteinGram;
        this.targetProteinGram = targetProteinGram;
        this.menitOlahraga = menitOlahraga;
        this.totalAirMl = totalAirMl;
        this.targetAirMl = targetAirMl;
        this.totalTidurJam = totalTidurJam;
        this.rataKualitasTidur = rataKualitasTidur;
        this.skorKontribusiAktivitas = skorKontribusiAktivitas;
        this.skorKesehatan = skorKesehatan;
        this.statusHarian = statusHarian;
        this.rekomendasi = Collections.unmodifiableList(rekomendasi);
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public double getBmi() {
        return bmi;
    }

    public String getKategoriBmi() {
        return kategoriBmi;
    }

    public double getBmr() {
        return bmr;
    }

    public double getTdee() {
        return tdee;
    }

    public double getTargetKalori() {
        return targetKalori;
    }

    public double getKaloriMasuk() {
        return kaloriMasuk;
    }

    public double getKaloriKeluar() {
        return kaloriKeluar;
    }

    public double getKaloriNetto() {
        return kaloriNetto;
    }

    public double getTotalProteinGram() {
        return totalProteinGram;
    }

    public double getTargetProteinGram() {
        return targetProteinGram;
    }

    public int getMenitOlahraga() {
        return menitOlahraga;
    }

    public int getTotalAirMl() {
        return totalAirMl;
    }

    public int getTargetAirMl() {
        return targetAirMl;
    }

    public double getTotalTidurJam() {
        return totalTidurJam;
    }

    public double getRataKualitasTidur() {
        return rataKualitasTidur;
    }

    public double getSkorKontribusiAktivitas() {
        return skorKontribusiAktivitas;
    }

    public int getSkorKesehatan() {
        return skorKesehatan;
    }

    public String getStatusHarian() {
        return statusHarian;
    }

    public List<RekomendasiKebiasaan> getRekomendasi() {
        return rekomendasi;
    }
}
