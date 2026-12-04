package smarthealth.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import smarthealth.exception.DatabaseOperationException;

/**
 * Pengelola koneksi JDBC MySQL dan inisialisasi skema otomatis.
 */
public final class DatabaseConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB = "db_smart_health";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    private DatabaseConnection() {
    }

    public static String getDbName() {
        return System.getProperty("smarthealth.db.name", DEFAULT_DB);
    }

    public static String getDbUser() {
        return System.getProperty("smarthealth.db.user", DEFAULT_USER);
    }

    public static String getDbPassword() {
        return System.getProperty("smarthealth.db.pass", DEFAULT_PASS);
    }

    private static String getServerUrl() {
        String host = System.getProperty("smarthealth.db.host", DEFAULT_HOST);
        String port = System.getProperty("smarthealth.db.port", DEFAULT_PORT);
        return "jdbc:mysql://" + host + ":" + port
                + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    private static String getDatabaseUrl() {
        String host = System.getProperty("smarthealth.db.host", DEFAULT_HOST);
        String port = System.getProperty("smarthealth.db.port", DEFAULT_PORT);
        return "jdbc:mysql://" + host + ":" + port + "/" + getDbName()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Driver juga dimuat otomatis oleh JDBC ServiceLoader jika ada di classpath.
        }
    }

    /**
     * Membuka koneksi baru ke database target.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getDatabaseUrl(), getDbUser(), getDbPassword());
    }

    /**
     * Mengecek apakah server MySQL dan database dapat diakses.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(2);
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Membuat database, 3 tabel utama, dan seed data awal apabila belum tersedia.
     */
    public static void initializeDatabaseIfNeeded() throws DatabaseOperationException {
        String dbName = getDbName();
        try (Connection serverConn = DriverManager.getConnection(getServerUrl(), getDbUser(), getDbPassword());
             Statement stmt = serverConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName + "` "
                    + "CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci");
        } catch (SQLException ex) {
            throw new DatabaseOperationException(
                    "Gagal terhubung ke server MySQL. Pastikan MySQL XAMPP sudah aktif.", ex);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `pengguna` ("
                    + "`id` INT(11) NOT NULL AUTO_INCREMENT,"
                    + "`nama` VARCHAR(100) NOT NULL,"
                    + "`usia` INT(11) NOT NULL,"
                    + "`jenis_kelamin` ENUM('LAKI_LAKI','PEREMPUAN') NOT NULL,"
                    + "`berat_kg` DOUBLE NOT NULL,"
                    + "`tinggi_cm` DOUBLE NOT NULL,"
                    + "`tingkat_aktivitas` ENUM('SEDENTARY','RINGAN','SEDANG','AKTIF','SANGAT_AKTIF') NOT NULL,"
                    + "`target_kesehatan` ENUM('MENURUNKAN_BERAT','MENJAGA_BERAT','MENAIKKAN_BERAT') NOT NULL,"
                    + "`created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`id`)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `aktivitas_harian` ("
                    + "`id` INT(11) NOT NULL AUTO_INCREMENT,"
                    + "`pengguna_id` INT(11) NOT NULL,"
                    + "`tanggal` DATE NOT NULL,"
                    + "`jenis_aktivitas` ENUM('FISIK','MAKAN','AIR','ISTIRAHAT') NOT NULL,"
                    + "`judul` VARCHAR(120) NOT NULL,"
                    + "`nilai_utama` DOUBLE NOT NULL,"
                    + "`nilai_sekunder` DOUBLE NOT NULL DEFAULT 0,"
                    + "`keterangan` VARCHAR(100) NOT NULL,"
                    + "`kalori_dampak` DOUBLE NOT NULL DEFAULT 0,"
                    + "`catatan` VARCHAR(255) DEFAULT '',"
                    + "`created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`id`),"
                    + "INDEX `idx_aktivitas_pengguna_tanggal` (`pengguna_id`, `tanggal`),"
                    + "CONSTRAINT `fk_aktivitas_pengguna` FOREIGN KEY (`pengguna_id`) "
                    + "REFERENCES `pengguna` (`id`) ON DELETE CASCADE ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS `riwayat_evaluasi` ("
                    + "`id` INT(11) NOT NULL AUTO_INCREMENT,"
                    + "`pengguna_id` INT(11) NOT NULL,"
                    + "`tanggal` DATE NOT NULL,"
                    + "`skor_kesehatan` INT(11) NOT NULL,"
                    + "`kalori_masuk` DOUBLE NOT NULL DEFAULT 0,"
                    + "`kalori_keluar` DOUBLE NOT NULL DEFAULT 0,"
                    + "`total_air_ml` DOUBLE NOT NULL DEFAULT 0,"
                    + "`total_tidur_jam` DOUBLE NOT NULL DEFAULT 0,"
                    + "`status_harian` VARCHAR(50) NOT NULL,"
                    + "`updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + "PRIMARY KEY (`id`),"
                    + "UNIQUE KEY `uq_evaluasi_pengguna_tanggal` (`pengguna_id`, `tanggal`),"
                    + "CONSTRAINT `fk_evaluasi_pengguna` FOREIGN KEY (`pengguna_id`) "
                    + "REFERENCES `pengguna` (`id`) ON DELETE CASCADE ON UPDATE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci");

            seedSampleDataIfEmpty(conn);
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Gagal menginisialisasi tabel pada database " + dbName, ex);
        }
    }

    private static void seedSampleDataIfEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM pengguna")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertUserSql = "INSERT INTO pengguna (nama, usia, jenis_kelamin, berat_kg, tinggi_cm, tingkat_aktivitas, target_kesehatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        int user1Id = -1;
        int user2Id = -1;

        try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "Hazmi Adzani");
            ps.setInt(2, 20);
            ps.setString(3, "LAKI_LAKI");
            ps.setDouble(4, 68.0);
            ps.setDouble(5, 172.0);
            ps.setString(6, "SEDANG");
            ps.setString(7, "MENJAGA_BERAT");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user1Id = keys.getInt(1);
                }
            }

            ps.setString(1, "Rina Kartika");
            ps.setInt(2, 21);
            ps.setString(3, "PEREMPUAN");
            ps.setDouble(4, 62.0);
            ps.setDouble(5, 160.0);
            ps.setString(6, "RINGAN");
            ps.setString(7, "MENURUNKAN_BERAT");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user2Id = keys.getInt(1);
                }
            }
        }

        LocalDate today = LocalDate.now();
        String insertActSql = "INSERT INTO aktivitas_harian "
                + "(pengguna_id, tanggal, jenis_aktivitas, judul, nilai_utama, nilai_sekunder, keterangan, kalori_dampak, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(insertActSql)) {
            if (user1Id > 0) {
                // Hari ini (CURDATE) - data realistis lengkap (skor sehat ~80+)
                addSeedActivity(ps, user1Id, today, "MAKAN", "Nasi Merah, Telur & Sayur", 580, 32, "SARAPAN", 580, "Sarapan tinggi serat");
                addSeedActivity(ps, user1Id, today, "MAKAN", "Nasi Ayam Panggang & Lalapan", 840, 48, "MAKAN_SIANG", 840, "Porsi makan siang seimbang");
                addSeedActivity(ps, user1Id, today, "MAKAN", "Ikan Bakar, Tahu & Tumis Kangkung", 760, 42, "MAKAN_MALAM", 760, "Makan malam protein tinggi");
                addSeedActivity(ps, user1Id, today, "MAKAN", "Pisang & Kacang Almond", 290, 9, "CAMILAN", 290, "Camilan sore");
                addSeedActivity(ps, user1Id, today, "FISIK", "Jogging Sore Kampus", 35, 0, "SEDANG", -291.55, "Lari santai keliling lapangan");
                addSeedActivity(ps, user1Id, today, "AIR", "Air Mineral Pagi-Siang", 1400, 0, "08:00 - 13:00", 0, "Botol minum 700 ml x 2");
                addSeedActivity(ps, user1Id, today, "AIR", "Air Putih Sore", 700, 0, "16:30", 0, "Setelah olahraga");
                addSeedActivity(ps, user1Id, today, "ISTIRAHAT", "Tidur Malam", 7.5, 4, "22:30 - 06:00", 0, "Tidur nyenyak tanpa terbangun");

                // H-1
                LocalDate h1 = today.minusDays(1);
                addSeedActivity(ps, user1Id, h1, "MAKAN", "Oatmeal Pisang & Telur", 520, 24, "SARAPAN", 520, "Sarapan praktis");
                addSeedActivity(ps, user1Id, h1, "MAKAN", "Soto Ayam & Nasi", 780, 36, "MAKAN_SIANG", 780, "Tanpa kulit goreng");
                addSeedActivity(ps, user1Id, h1, "MAKAN", "Pepes Ikan & Sayur Asem", 690, 38, "MAKAN_MALAM", 690, "Makan malam ringan");
                addSeedActivity(ps, user1Id, h1, "FISIK", "Bersepeda Santai", 40, 0, "RINGAN", -190.4, "Rute sekitar kampus");
                addSeedActivity(ps, user1Id, h1, "AIR", "Minum Harian", 2400, 0, "08:00 - 20:00", 0, "Target hidrasi tercapai");
                addSeedActivity(ps, user1Id, h1, "ISTIRAHAT", "Tidur Malam", 8.0, 5, "22:00 - 06:00", 0, "Bangun segar");

                // H-2
                LocalDate h2 = today.minusDays(2);
                addSeedActivity(ps, user1Id, h2, "MAKAN", "Roti Gandum & Susu", 480, 20, "SARAPAN", 480, "Sarapan cepat");
                addSeedActivity(ps, user1Id, h2, "MAKAN", "Ayam Geprek & Es Teh", 1050, 40, "MAKAN_SIANG", 1050, "Porsi agak besar");
                addSeedActivity(ps, user1Id, h2, "MAKAN", "Mie Kuah & Telur", 620, 18, "MAKAN_MALAM", 620, "Makan malam larut");
                addSeedActivity(ps, user1Id, h2, "FISIK", "Jalan Kaki Kampus", 20, 0, "RINGAN", -95.2, "Jalan cepat antar gedung");
                addSeedActivity(ps, user1Id, h2, "AIR", "Air Putih", 1600, 0, "09:00 - 18:00", 0, "Masih agak kurang");
                addSeedActivity(ps, user1Id, h2, "ISTIRAHAT", "Tidur Malam", 6.0, 3, "00:00 - 06:00", 0, "Begadang nugas");

                // H-3
                LocalDate h3 = today.minusDays(3);
                addSeedActivity(ps, user1Id, h3, "MAKAN", "Nasi Uduk & Tempe", 590, 21, "SARAPAN", 590, "Sarapan pagi");
                addSeedActivity(ps, user1Id, h3, "MAKAN", "Gado-Gado & Telur Rebus", 720, 29, "MAKAN_SIANG", 720, "Banyak sayuran");
                addSeedActivity(ps, user1Id, h3, "MAKAN", "Sup Daging & Nasi", 810, 44, "MAKAN_MALAM", 810, "Makan malam hangat");
                addSeedActivity(ps, user1Id, h3, "FISIK", "Badminton Bersama", 45, 0, "SEDANG", -374.85, "2 set permainan");
                addSeedActivity(ps, user1Id, h3, "AIR", "Air Mineral & Isotonik", 2700, 0, "07:30 - 21:00", 0, "Hidrasi tercukupi");
                addSeedActivity(ps, user1Id, h3, "ISTIRAHAT", "Tidur Malam", 7.5, 4, "22:30 - 06:00", 0, "Cukup pulas");

                // H-4
                LocalDate h4 = today.minusDays(4);
                addSeedActivity(ps, user1Id, h4, "MAKAN", "Bubur Ayam Komplit", 540, 22, "SARAPAN", 540, "Tanpa kerupuk berlebih");
                addSeedActivity(ps, user1Id, h4, "MAKAN", "Nasi Padang Rendang", 960, 42, "MAKAN_SIANG", 960, "Porsi sedang");
                addSeedActivity(ps, user1Id, h4, "MAKAN", "Salad Buah & Yogurt", 410, 14, "MAKAN_MALAM", 410, "Makan malam ringan");
                addSeedActivity(ps, user1Id, h4, "FISIK", "Latihan Kekuatan Ringan", 30, 0, "SEDANG", -249.9, "Push-up dan plank");
                addSeedActivity(ps, user1Id, h4, "AIR", "Air Mineral Harian", 2200, 0, "08:00 - 20:00", 0, "Terjaga");
                addSeedActivity(ps, user1Id, h4, "ISTIRAHAT", "Tidur Malam", 7.0, 4, "23:00 - 06:00", 0, "Tidur teratur");
            }
            if (user2Id > 0) {
                addSeedActivity(ps, user2Id, today, "MAKAN", "Overnight Oats & Chia", 380, 16, "SARAPAN", 380, "Menu sarapan rendah kalori");
                addSeedActivity(ps, user2Id, today, "MAKAN", "Salad Dada Ayam Panggang", 480, 38, "MAKAN_SIANG", 480, "Defisit kalori terkontrol");
                addSeedActivity(ps, user2Id, today, "MAKAN", "Sup Tahu Sayur", 360, 22, "MAKAN_MALAM", 360, "Makan malam ringan");
                addSeedActivity(ps, user2Id, today, "FISIK", "Jalan Cepat Sore", 35, 0, "RINGAN", -151.9, "Jalan cepat 35 menit");
                addSeedActivity(ps, user2Id, today, "AIR", "Air Putih Harian", 1900, 0, "08:00 - 18:00", 0, "Mendekati target harian");
                addSeedActivity(ps, user2Id, today, "ISTIRAHAT", "Tidur Malam", 7.5, 4, "22:30 - 06:00", 0, "Cukup istirahat");
            }
            ps.executeBatch();
        }
    }

    private static void addSeedActivity(
            PreparedStatement ps,
            int penggunaId,
            LocalDate tanggal,
            String jenis,
            String judul,
            double nilaiUtama,
            double nilaiSekunder,
            String keterangan,
            double kaloriDampak,
            String catatan
    ) throws SQLException {
        ps.setInt(1, penggunaId);
        ps.setDate(2, java.sql.Date.valueOf(tanggal));
        ps.setString(3, jenis);
        ps.setString(4, judul);
        ps.setDouble(5, nilaiUtama);
        ps.setDouble(6, nilaiSekunder);
        ps.setString(7, keterangan);
        ps.setDouble(8, kaloriDampak);
        ps.setString(9, catatan);
        ps.addBatch();
    }
}
