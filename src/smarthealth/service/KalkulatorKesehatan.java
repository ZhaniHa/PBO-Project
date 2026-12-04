package smarthealth.service;

import smarthealth.model.JenisKelamin;
import smarthealth.model.Pengguna;

/**
 * Layanan kalkulasi metrik kesehatan: BMI, BMR (Mifflin-St Jeor), TDEE, target kalori, dan target hidrasi.
 */
public class KalkulatorKesehatan {

    public double hitungBMI(double beratKg, double tinggiCm) {
        if (tinggiCm <= 0) {
            return 0;
        }
        double tinggiMeter = tinggiCm / 100.0;
        return beratKg / (tinggiMeter * tinggiMeter);
    }

    public String kategoriBMI(double bmi) {
        if (bmi < 18.5) {
            return "Kurus (Underweight)";
        }
        if (bmi < 25.0) {
            return "Normal (Ideal)";
        }
        if (bmi < 30.0) {
            return "Berlebih (Overweight)";
        }
        return "Obesitas";
    }

    /**
     * Menghitung Basal Metabolic Rate menggunakan rumus Mifflin-St Jeor.
     */
    public double hitungBMR(Pengguna p) {
        double dasar = (10.0 * p.getBeratKg()) + (6.25 * p.getTinggiCm()) - (5.0 * p.getUsia());
        return (p.getJenisKelamin() == JenisKelamin.LAKI_LAKI) ? dasar + 5.0 : dasar - 161.0;
    }

    /**
     * Total Daily Energy Expenditure = BMR x faktor tingkat aktivitas.
     */
    public double hitungTDEE(Pengguna p) {
        return hitungBMR(p) * p.getTingkatAktivitas().getFaktorPengali();
    }

    /**
     * Mendelegasikan penyesuaian target kalori secara polimorfik ke StrategiTarget pengguna.
     */
    public double hitungTargetKalori(Pengguna p) {
        double tdee = hitungTDEE(p);
        return p.getStrategiTarget().hitungTargetKalori(tdee, p.getJenisKelamin());
    }

    /**
     * Kebutuhan air harian (ml): minimal 1500 ml atau 35 ml/kg + tambahan saat olahraga.
     */
    public int hitungTargetAirMl(Pengguna p, int menitOlahraga) {
        double kebutuhan = (p.getBeratKg() * 35.0) + ((Math.max(0, menitOlahraga) / 30.0) * 500.0);
        return (int) Math.round(Math.max(1500.0, kebutuhan));
    }

    /**
     * Kebutuhan protein harian (gram) menyesuaikan strategi target kesehatan pengguna.
     */
    public double hitungTargetProteinGram(Pengguna p) {
        double faktor = switch (p.getStrategiTarget().getJenisTarget()) {
            case MENAIKKAN_BERAT -> 1.6;
            case MENURUNKAN_BERAT -> 1.4;
            case MENJAGA_BERAT -> 1.2;
        };
        return Math.round(p.getBeratKg() * faktor);
    }
}
