-- SmartHealthLife - UAS PBO Tema D03
-- Database: db_smart_health
-- Siap di-import via phpMyAdmin atau MySQL CLI (XAMPP)

CREATE DATABASE IF NOT EXISTS `db_smart_health`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `db_smart_health`;

-- =========================================================
-- 1. Tabel pengguna
-- =========================================================
CREATE TABLE IF NOT EXISTS `pengguna` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `nama` VARCHAR(100) NOT NULL,
  `usia` INT(11) NOT NULL,
  `jenis_kelamin` ENUM('LAKI_LAKI','PEREMPUAN') NOT NULL,
  `berat_kg` DOUBLE NOT NULL,
  `tinggi_cm` DOUBLE NOT NULL,
  `tingkat_aktivitas` ENUM('SEDENTARY','RINGAN','SEDANG','AKTIF','SANGAT_AKTIF') NOT NULL,
  `target_kesehatan` ENUM('MENURUNKAN_BERAT','MENJAGA_BERAT','MENAIKKAN_BERAT') NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =========================================================
-- 2. Tabel aktivitas_harian
-- =========================================================
CREATE TABLE IF NOT EXISTS `aktivitas_harian` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `pengguna_id` INT(11) NOT NULL,
  `tanggal` DATE NOT NULL,
  `jenis_aktivitas` ENUM('FISIK','MAKAN','AIR','ISTIRAHAT') NOT NULL,
  `judul` VARCHAR(120) NOT NULL,
  `nilai_utama` DOUBLE NOT NULL,
  `nilai_sekunder` DOUBLE NOT NULL DEFAULT 0,
  `keterangan` VARCHAR(100) NOT NULL,
  `kalori_dampak` DOUBLE NOT NULL DEFAULT 0,
  `catatan` VARCHAR(255) DEFAULT '',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_aktivitas_pengguna_tanggal` (`pengguna_id`, `tanggal`),
  CONSTRAINT `fk_aktivitas_pengguna`
    FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =========================================================
-- 3. Tabel riwayat_evaluasi
-- =========================================================
CREATE TABLE IF NOT EXISTS `riwayat_evaluasi` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `pengguna_id` INT(11) NOT NULL,
  `tanggal` DATE NOT NULL,
  `skor_kesehatan` INT(11) NOT NULL,
  `kalori_masuk` DOUBLE NOT NULL DEFAULT 0,
  `kalori_keluar` DOUBLE NOT NULL DEFAULT 0,
  `total_air_ml` DOUBLE NOT NULL DEFAULT 0,
  `total_tidur_jam` DOUBLE NOT NULL DEFAULT 0,
  `status_harian` VARCHAR(50) NOT NULL,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_evaluasi_pengguna_tanggal` (`pengguna_id`, `tanggal`),
  CONSTRAINT `fk_evaluasi_pengguna` FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =========================================================
-- 4. Seed Data Awal 5 Hari Terakhir (hanya diisi jika tabel pengguna kosong)
-- =========================================================
INSERT INTO `pengguna` (`id`, `nama`, `usia`, `jenis_kelamin`, `berat_kg`, `tinggi_cm`, `tingkat_aktivitas`, `target_kesehatan`)
SELECT 1, 'Hazmi Adzani', 20, 'LAKI_LAKI', 68.0, 172.0, 'SEDANG', 'MENJAGA_BERAT'
WHERE NOT EXISTS (SELECT 1 FROM `pengguna` LIMIT 1);

INSERT INTO `pengguna` (`id`, `nama`, `usia`, `jenis_kelamin`, `berat_kg`, `tinggi_cm`, `tingkat_aktivitas`, `target_kesehatan`)
SELECT 2, 'Rina Kartika', 21, 'PEREMPUAN', 62.0, 160.0, 'RINGAN', 'MENURUNKAN_BERAT'
WHERE NOT EXISTS (SELECT 1 FROM `pengguna` WHERE `id` = 2);

-- Pengguna 1: Hari ini (CURDATE)
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'MAKAN', 'Nasi Merah, Telur & Sayur', 580, 32, 'SARAPAN', 580, 'Sarapan tinggi serat'
WHERE NOT EXISTS (SELECT 1 FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() LIMIT 1);

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'MAKAN', 'Nasi Ayam Panggang & Lalapan', 840, 48, 'MAKAN_SIANG', 840, 'Porsi makan siang seimbang'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `judul` = 'Nasi Ayam Panggang & Lalapan') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'MAKAN', 'Ikan Bakar, Tahu & Tumis Kangkung', 760, 42, 'MAKAN_MALAM', 760, 'Makan malam protein tinggi'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `judul` = 'Ikan Bakar, Tahu & Tumis Kangkung') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'MAKAN', 'Pisang & Kacang Almond', 290, 9, 'CAMILAN', 290, 'Camilan sore'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `judul` = 'Pisang & Kacang Almond') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'FISIK', 'Jogging Sore Kampus', 35, 0, 'SEDANG', -291.55, 'Lari santai keliling lapangan'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `jenis_aktivitas` = 'FISIK') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'AIR', 'Air Mineral Pagi-Siang', 1400, 0, '08:00 - 13:00', 0, 'Botol minum 700 ml x 2'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `judul` = 'Air Mineral Pagi-Siang') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'AIR', 'Air Putih Sore', 700, 0, '16:30', 0, 'Setelah olahraga'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `judul` = 'Air Putih Sore') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, CURDATE(), 'ISTIRAHAT', 'Tidur Malam', 7.5, 4, '22:30 - 06:00', 0, 'Tidur nyenyak tanpa terbangun'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = CURDATE() AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;

-- Pengguna 1: H-1 s.d. H-4
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'MAKAN', 'Oatmeal Pisang & Telur', 520, 24, 'SARAPAN', 520, 'Sarapan praktis'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY)) = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'MAKAN', 'Soto Ayam & Nasi', 780, 36, 'MAKAN_SIANG', 780, 'Tanpa kulit goreng'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND `judul` = 'Soto Ayam & Nasi') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'MAKAN', 'Pepes Ikan & Sayur Asem', 690, 38, 'MAKAN_MALAM', 690, 'Makan malam ringan'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND `judul` = 'Pepes Ikan & Sayur Asem') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'FISIK', 'Bersepeda Santai', 40, 0, 'RINGAN', -190.4, 'Rute sekitar kampus'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND `jenis_aktivitas` = 'FISIK') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'AIR', 'Minum Harian', 2400, 0, '08:00 - 20:00', 0, 'Target hidrasi tercapai'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND `jenis_aktivitas` = 'AIR') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'ISTIRAHAT', 'Tidur Malam', 8.0, 5, '22:00 - 06:00', 0, 'Bangun segar'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'MAKAN', 'Roti Gandum & Susu', 480, 20, 'SARAPAN', 480, 'Sarapan cepat'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY)) = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'MAKAN', 'Ayam Geprek & Es Teh', 1050, 40, 'MAKAN_SIANG', 1050, 'Porsi agak besar'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND `judul` = 'Ayam Geprek & Es Teh') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'MAKAN', 'Mie Kuah & Telur', 620, 18, 'MAKAN_MALAM', 620, 'Makan malam larut'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND `judul` = 'Mie Kuah & Telur') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'FISIK', 'Jalan Kaki Kampus', 20, 0, 'RINGAN', -95.2, 'Jalan cepat antar gedung'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND `jenis_aktivitas` = 'FISIK') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'AIR', 'Air Putih', 1600, 0, '09:00 - 18:00', 0, 'Masih agak kurang'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND `jenis_aktivitas` = 'AIR') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'ISTIRAHAT', 'Tidur Malam', 6.0, 3, '00:00 - 06:00', 0, 'Begadang nugas'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'MAKAN', 'Nasi Uduk & Tempe', 590, 21, 'SARAPAN', 590, 'Sarapan pagi'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY)) = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'MAKAN', 'Gado-Gado & Telur Rebus', 720, 29, 'MAKAN_SIANG', 720, 'Banyak sayuran'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND `judul` = 'Gado-Gado & Telur Rebus') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'MAKAN', 'Sup Daging & Nasi', 810, 44, 'MAKAN_MALAM', 810, 'Makan malam hangat'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND `judul` = 'Sup Daging & Nasi') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'FISIK', 'Badminton Bersama', 45, 0, 'SEDANG', -374.85, '2 set permainan'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND `jenis_aktivitas` = 'FISIK') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'AIR', 'Air Mineral & Isotonik', 2700, 0, '07:30 - 21:00', 0, 'Hidrasi tercukupi'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND `jenis_aktivitas` = 'AIR') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'ISTIRAHAT', 'Tidur Malam', 7.5, 4, '22:30 - 06:00', 0, 'Cukup pulas'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;

INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'MAKAN', 'Bubur Ayam Komplit', 540, 22, 'SARAPAN', 540, 'Tanpa kerupuk berlebih'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY)) = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'MAKAN', 'Nasi Padang Rendang', 960, 42, 'MAKAN_SIANG', 960, 'Porsi sedang'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY) AND `judul` = 'Nasi Padang Rendang') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'MAKAN', 'Salad Buah & Yogurt', 410, 14, 'MAKAN_MALAM', 410, 'Makan malam ringan'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY) AND `judul` = 'Salad Buah & Yogurt') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'FISIK', 'Latihan Kekuatan Ringan', 30, 0, 'SEDANG', -249.9, 'Push-up dan plank'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY) AND `jenis_aktivitas` = 'FISIK') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'AIR', 'Air Mineral Harian', 2200, 0, '08:00 - 20:00', 0, 'Terjaga'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY) AND `jenis_aktivitas` = 'AIR') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'ISTIRAHAT', 'Tidur Malam', 7.0, 4, '23:00 - 06:00', 0, 'Tidur teratur'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 1 AND `tanggal` = DATE_SUB(CURDATE(), INTERVAL 4 DAY) AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;

-- Pengguna 2
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'MAKAN', 'Overnight Oats & Chia', 380, 16, 'SARAPAN', 380, 'Menu sarapan rendah kalori'
WHERE NOT EXISTS (SELECT 1 FROM `aktivitas_harian` WHERE `pengguna_id` = 2 LIMIT 1);
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'MAKAN', 'Salad Dada Ayam Panggang', 480, 38, 'MAKAN_SIANG', 480, 'Defisit kalori terkontrol'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 2 AND `tanggal` = CURDATE() AND `judul` = 'Salad Dada Ayam Panggang') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'MAKAN', 'Sup Tahu Sayur', 360, 22, 'MAKAN_MALAM', 360, 'Makan malam ringan'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 2 AND `tanggal` = CURDATE() AND `judul` = 'Sup Tahu Sayur') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'FISIK', 'Jalan Cepat Sore', 35, 0, 'RINGAN', -151.9, 'Jalan cepat 35 menit'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 2 AND `tanggal` = CURDATE() AND `jenis_aktivitas` = 'FISIK') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'AIR', 'Air Putih Harian', 1900, 0, '08:00 - 18:00', 0, 'Mendekati target harian'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 2 AND `tanggal` = CURDATE() AND `jenis_aktivitas` = 'AIR') = 0;
INSERT INTO `aktivitas_harian` (`pengguna_id`, `tanggal`, `jenis_aktivitas`, `judul`, `nilai_utama`, `nilai_sekunder`, `keterangan`, `kalori_dampak`, `catatan`)
SELECT 2, CURDATE(), 'ISTIRAHAT', 'Tidur Malam', 7.5, 4, '22:30 - 06:00', 0, 'Cukup istirahat'
WHERE (SELECT COUNT(*) FROM `aktivitas_harian` WHERE `pengguna_id` = 2 AND `tanggal` = CURDATE() AND `jenis_aktivitas` = 'ISTIRAHAT') = 0;
