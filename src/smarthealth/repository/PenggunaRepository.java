package smarthealth.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import smarthealth.config.DatabaseConnection;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.JenisKelamin;
import smarthealth.model.JenisTarget;
import smarthealth.model.Pengguna;
import smarthealth.model.StrategiTarget;
import smarthealth.model.TingkatAktivitas;

/**
 * Repository JDBC untuk operasi CRUD tabel pengguna.
 */
public class PenggunaRepository {

    public List<Pengguna> findAll() throws DatabaseOperationException {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT id, nama, usia, jenis_kelamin, berat_kg, tinggi_cm, tingkat_aktivitas, target_kesehatan "
                + "FROM pengguna ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException | DataKesehatanTidakValidException ex) {
            throw new DatabaseOperationException("Gagal memuat daftar pengguna dari database.", ex);
        }
        return list;
    }

    public Pengguna findById(int id) throws DatabaseOperationException {
        String sql = "SELECT id, nama, usia, jenis_kelamin, berat_kg, tinggi_cm, tingkat_aktivitas, target_kesehatan "
                + "FROM pengguna WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException | DataKesehatanTidakValidException ex) {
            throw new DatabaseOperationException("Gagal mencari pengguna dengan ID " + id, ex);
        }
        return null;
    }

    public Pengguna insert(Pengguna pengguna) throws DatabaseOperationException {
        String sql = "INSERT INTO pengguna (nama, usia, jenis_kelamin, berat_kg, tinggi_cm, tingkat_aktivitas, target_kesehatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindStatement(ps, pengguna);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pengguna.setId(keys.getInt(1));
                }
            }
            return pengguna;
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menyimpan pengguna baru ke database.", ex);
        }
    }

    public void update(Pengguna pengguna) throws DatabaseOperationException {
        String sql = "UPDATE pengguna SET nama = ?, usia = ?, jenis_kelamin = ?, berat_kg = ?, "
                + "tinggi_cm = ?, tingkat_aktivitas = ?, target_kesehatan = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStatement(ps, pengguna);
            ps.setInt(8, pengguna.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal memperbarui profil pengguna.", ex);
        }
    }

    public void delete(int id) throws DatabaseOperationException {
        String sql = "DELETE FROM pengguna WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menghapus pengguna dari database.", ex);
        }
    }

    private void bindStatement(PreparedStatement ps, Pengguna p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setInt(2, p.getUsia());
        ps.setString(3, p.getJenisKelamin().name());
        ps.setDouble(4, p.getBeratKg());
        ps.setDouble(5, p.getTinggiCm());
        ps.setString(6, p.getTingkatAktivitas().name());
        ps.setString(7, p.getStrategiTarget().getJenisTarget().name());
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException, DataKesehatanTidakValidException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        int usia = rs.getInt("usia");
        JenisKelamin jk = JenisKelamin.valueOf(rs.getString("jenis_kelamin"));
        double berat = rs.getDouble("berat_kg");
        double tinggi = rs.getDouble("tinggi_cm");
        TingkatAktivitas tingkat = TingkatAktivitas.valueOf(rs.getString("tingkat_aktivitas"));
        JenisTarget target = JenisTarget.valueOf(rs.getString("target_kesehatan"));
        return new Pengguna(id, nama, usia, jk, berat, tinggi, tingkat, StrategiTarget.dariJenis(target));
    }
}
