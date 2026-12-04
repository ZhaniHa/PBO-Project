package smarthealth.repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import smarthealth.config.DatabaseConnection;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.AktivitasFisik;
import smarthealth.model.AktivitasHarian;
import smarthealth.model.CatatanHarian;
import smarthealth.model.IntensitasOlahraga;
import smarthealth.model.KonsumsiAir;
import smarthealth.model.PolaMakan;
import smarthealth.model.WaktuIstirahat;
import smarthealth.model.WaktuMakan;
import smarthealth.service.RingkasanAnalisisHarian;

/**
 * Repository JDBC untuk operasi polimorfik aktivitas_harian dan riwayat_evaluasi.
 */
public class AktivitasRepository {

    public CatatanHarian findByPenggunaAndTanggal(int penggunaId, LocalDate tanggal, double beratKg)
            throws DatabaseOperationException {
        try {
            CatatanHarian catatan = new CatatanHarian(tanggal);
            String sql = "SELECT id, pengguna_id, tanggal, jenis_aktivitas, judul, nilai_utama, nilai_sekunder, "
                    + "keterangan, catatan FROM aktivitas_harian "
                    + "WHERE pengguna_id = ? AND tanggal = ? ORDER BY id DESC";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, penggunaId);
                ps.setDate(2, Date.valueOf(tanggal));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        catatan.tambahAktivitas(mapRowToSubclass(rs, beratKg));
                    }
                }
            }
            return catatan;
        } catch (SQLException | DataKesehatanTidakValidException ex) {
            throw new DatabaseOperationException("Gagal memuat catatan aktivitas harian.", ex);
        }
    }

    public Map<LocalDate, CatatanHarian> findRiwayatByPengguna(
            int penggunaId,
            LocalDate dari,
            LocalDate sampai,
            double beratKg
    ) throws DatabaseOperationException {
        Map<LocalDate, CatatanHarian> map = new LinkedHashMap<>();
        try {
            LocalDate cursor = dari;
            while (!cursor.isAfter(sampai)) {
                map.put(cursor, new CatatanHarian(cursor));
                cursor = cursor.plusDays(1);
            }

            String sql = "SELECT id, pengguna_id, tanggal, jenis_aktivitas, judul, nilai_utama, nilai_sekunder, "
                    + "keterangan, catatan FROM aktivitas_harian "
                    + "WHERE pengguna_id = ? AND tanggal BETWEEN ? AND ? ORDER BY tanggal ASC, id ASC";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, penggunaId);
                ps.setDate(2, Date.valueOf(dari));
                ps.setDate(3, Date.valueOf(sampai));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LocalDate tgl = rs.getDate("tanggal").toLocalDate();
                        CatatanHarian catatan = map.computeIfAbsent(tgl, key -> {
                            try {
                                return new CatatanHarian(key);
                            } catch (DataKesehatanTidakValidException e) {
                                throw new IllegalStateException(e);
                            }
                        });
                        catatan.tambahAktivitas(mapRowToSubclass(rs, beratKg));
                    }
                }
            }
            return map;
        } catch (SQLException | DataKesehatanTidakValidException ex) {
            throw new DatabaseOperationException("Gagal memuat riwayat aktivitas pengguna.", ex);
        }
    }

    public AktivitasHarian insert(AktivitasHarian aktivitas) throws DatabaseOperationException {
        String sql = "INSERT INTO aktivitas_harian "
                + "(pengguna_id, tanggal, jenis_aktivitas, judul, nilai_utama, nilai_sekunder, keterangan, kalori_dampak, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindStatement(ps, aktivitas);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    aktivitas.setId(keys.getInt(1));
                }
            }
            return aktivitas;
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menyimpan aktivitas ke database.", ex);
        }
    }

    public void update(AktivitasHarian aktivitas) throws DatabaseOperationException {
        String sql = "UPDATE aktivitas_harian SET pengguna_id = ?, tanggal = ?, jenis_aktivitas = ?, judul = ?, "
                + "nilai_utama = ?, nilai_sekunder = ?, keterangan = ?, kalori_dampak = ?, catatan = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStatement(ps, aktivitas);
            ps.setInt(10, aktivitas.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal memperbarui data aktivitas.", ex);
        }
    }

    public void delete(int aktivitasId) throws DatabaseOperationException {
        String sql = "DELETE FROM aktivitas_harian WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, aktivitasId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menghapus aktivitas dari database.", ex);
        }
    }

    public void simpanRingkasanEvaluasi(int penggunaId, LocalDate tanggal, RingkasanAnalisisHarian hasil)
            throws DatabaseOperationException {
        String sql = "INSERT INTO riwayat_evaluasi "
                + "(pengguna_id, tanggal, skor_kesehatan, kalori_masuk, kalori_keluar, total_air_ml, total_tidur_jam, status_harian) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "skor_kesehatan = VALUES(skor_kesehatan), "
                + "kalori_masuk = VALUES(kalori_masuk), "
                + "kalori_keluar = VALUES(kalori_keluar), "
                + "total_air_ml = VALUES(total_air_ml), "
                + "total_tidur_jam = VALUES(total_tidur_jam), "
                + "status_harian = VALUES(status_harian)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, penggunaId);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setInt(3, hasil.getSkorKesehatan());
            ps.setDouble(4, hasil.getKaloriMasuk());
            ps.setDouble(5, hasil.getKaloriKeluar());
            ps.setDouble(6, hasil.getTotalAirMl());
            ps.setDouble(7, hasil.getTotalTidurJam());
            ps.setString(8, hasil.getStatusHarian());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menyimpan ringkasan evaluasi harian.", ex);
        }
    }

    public record StatistikEvaluasi(int jumlahHariTercatat, double rataRataSkor, int skorTertinggi) {
    }

    public StatistikEvaluasi getStatistikEvaluasi(int penggunaId) throws DatabaseOperationException {
        String sql = "SELECT COUNT(*) AS jml, COALESCE(AVG(skor_kesehatan), 0) AS avg_skor, "
                + "COALESCE(MAX(skor_kesehatan), 0) AS max_skor "
                + "FROM riwayat_evaluasi WHERE pengguna_id = ? AND skor_kesehatan > 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, penggunaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StatistikEvaluasi(
                            rs.getInt("jml"),
                            rs.getDouble("avg_skor"),
                            rs.getInt("max_skor")
                    );
                }
            }
            return new StatistikEvaluasi(0, 0.0, 0);
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal memuat statistik evaluasi dari database.", ex);
        }
    }

    private void bindStatement(PreparedStatement ps, AktivitasHarian a) throws SQLException {
        ps.setInt(1, a.getPenggunaId());
        ps.setDate(2, Date.valueOf(a.getTanggal()));
        ps.setString(3, a.getJenisKode());
        ps.setString(4, a.getJudul());
        ps.setDouble(5, a.getNilaiUtama());
        ps.setDouble(6, a.getNilaiSekunder());
        ps.setString(7, a.getKeteranganDb());
        ps.setDouble(8, a.hitungDampakKalori());
        ps.setString(9, a.getCatatan());
    }

    private AktivitasHarian mapRowToSubclass(ResultSet rs, double beratKg)
            throws SQLException, DataKesehatanTidakValidException {
        int id = rs.getInt("id");
        int penggunaId = rs.getInt("pengguna_id");
        LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
        String jenis = rs.getString("jenis_aktivitas");
        String judul = rs.getString("judul");
        double nilaiUtama = rs.getDouble("nilai_utama");
        double nilaiSekunder = rs.getDouble("nilai_sekunder");
        String keterangan = rs.getString("keterangan");
        String catatan = rs.getString("catatan");

        return switch (jenis) {
            case "FISIK" -> new AktivitasFisik(
                    id,
                    penggunaId,
                    tanggal,
                    judul,
                    (int) Math.round(nilaiUtama),
                    parseIntensitas(keterangan),
                    beratKg,
                    catatan
            );
            case "MAKAN" -> new PolaMakan(
                    id,
                    penggunaId,
                    tanggal,
                    judul,
                    nilaiUtama,
                    nilaiSekunder,
                    parseWaktuMakan(keterangan),
                    catatan
            );
            case "AIR" -> new KonsumsiAir(
                    id,
                    penggunaId,
                    tanggal,
                    judul,
                    (int) Math.round(nilaiUtama),
                    keterangan,
                    catatan
            );
            case "ISTIRAHAT" -> new WaktuIstirahat(
                    id,
                    penggunaId,
                    tanggal,
                    judul,
                    nilaiUtama,
                    (int) Math.round(nilaiSekunder),
                    keterangan,
                    catatan
            );
            default -> throw new DataKesehatanTidakValidException("Jenis aktivitas tidak dikenal: " + jenis);
        };
    }

    private IntensitasOlahraga parseIntensitas(String raw) {
        try {
            return IntensitasOlahraga.valueOf(raw);
        } catch (Exception ex) {
            return IntensitasOlahraga.SEDANG;
        }
    }

    private WaktuMakan parseWaktuMakan(String raw) {
        try {
            return WaktuMakan.valueOf(raw);
        } catch (Exception ex) {
            return WaktuMakan.MAKAN_SIANG;
        }
    }
}
