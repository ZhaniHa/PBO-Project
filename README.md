# SmartHealthLife - Smart Personal Health & Lifestyle Management (UAS PBO D03)

Aplikasi desktop **Java Swing (FlatLaf 3.5.4) & MySQL (JDBC)** untuk mengelola pola hidup sehat harian meliputi profil pengguna dan target kesehatan, pencatatan aktivitas fisik, pola makan, konsumsi air, waktu istirahat, estimasi BMI/BMR/TDEE/kalori/protein harian, grafik tren 7 hari interaktif, ekspor CSV, serta rekomendasi kebiasaan sehat otomatis.

## Struktur Project
- `database/db_smart_health.sql` - Skema 3 tabel (`pengguna`, `aktivitas_harian`, `riwayat_evaluasi`) beserta seed data 5 hari terakhir.
- `lib/mysql-connector-j-26.10.0.jar` - Driver JDBC MySQL.
- `lib/flatlaf-3.5.4.jar` - Look & Feel FlatLaf untuk Java Swing.
- `src/smarthealth/` - Kode sumber Java terstruktur dalam paket `config`, `exception`, `model`, `service`, `repository`, `ui`, dan `ui/components`.
- `test/smarthealth/SmartHealthTestRunner.java` - Runner 14 skenario pengujian otomatis (`T01-T14`).
- `build.bat`, `run.bat`, `run_tests.bat` - Skrip kompilasi, menjalankan aplikasi, dan menjalankan pengujian.

## Penerapan Konsep PBO
1. **Encapsulation**: Seluruh atribut pada `Pengguna`, `AktivitasHarian`, `AktivitasFisik`, `PolaMakan`, `KonsumsiAir`, `WaktuIstirahat`, dan `CatatanHarian` bersifat `private` dengan validasi setter.
2. **Abstraction**: `AktivitasHarian` (abstract class), `StrategiTarget` (interface), dan `DapatDievaluasi` (interface).
3. **Inheritance**: `AktivitasFisik`, `PolaMakan`, `KonsumsiAir`, dan `WaktuIstirahat` mewarisi `AktivitasHarian`.
4. **Polymorphism**: Overriding `hitungDampakKalori()`, `hitungSkorKontribusi()`, `getRingkasanDetail()`, serta Strategy Pattern `StrategiTarget` (`TargetMenurunkanBerat`, `TargetMenjagaBerat`, `TargetMenaikkanBerat`).
5. **Association, Aggregation, & Composition**:
   - *Aggregation*: `Pengguna` memiliki referensi `StrategiTarget`.
   - *Composition*: `CatatanHarian` mengelola koleksi `List<AktivitasHarian>`.
6. **Exception Handling & Collection**: Checked exception `DataKesehatanTidakValidException` dan `DatabaseOperationException`, serta penggunaan `ArrayList`, `List`, dan `LinkedHashMap`.

## Cara Menjalankan
1. Nyalakan **MySQL** di XAMPP Control Panel (port `3306`, user `root`, password kosong).
2. *(Opsional)* Import `database/db_smart_health.sql` via phpMyAdmin. Aplikasi juga otomatis membuat database & tabel saat pertama dijalankan.
3. Jalankan `run.bat` untuk membuka aplikasi desktop, atau `run_tests.bat` untuk menjalankan 14 skenario pengujian.

## Cara Membuka di Apache NetBeans
1. Buat project baru **Java with Ant -> Java Application** (arahkan Source Package Folder ke `src`).
2. Tambahkan `lib/mysql-connector-j-26.10.0.jar` dan `lib/flatlaf-3.5.4.jar` ke **Libraries (Classpath)**.
3. Atur Main Class ke `smarthealth.Main` lalu tekan **Run**.
