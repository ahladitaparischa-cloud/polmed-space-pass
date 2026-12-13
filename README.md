# Polmed Space Pass

Aplikasi desktop Java Swing untuk pengelolaan peminjaman fasilitas, laboratorium, studio, dan ruang Gedung N Politeknik Negeri Medan. Penggunanya adalah mahasiswa/pengurus HMPS yang mengajukan peminjaman dan admin prodi yang memutuskan.

## Masalah yang diselesaikan
Peminjaman fasilitas dan ruang membutuhkan pencatatan pengajuan, pemeriksaan jadwal yang bentrok, persetujuan, dan surat izin. Aplikasi ini menyatukan alur itu: pengajuan, persetujuan admin, penerbitan surat PDF ber-QR, hingga pengembalian dan laporan.

## Teknologi
- Java 17, Maven, Swing, MySQL/JDBC
- PDFBox 3 untuk surat persetujuan PDF
- ZXing untuk QR Code verifikasi

## Fitur yang tersedia dalam paket ini
- Login NIM/username dengan password PBKDF2.
- Setup admin pertama melalui tombol **Buat Admin Pertama / Setup Akun**. Tombol ini hanya dapat membuat admin jika belum ada akun ADMIN_PRODI.
- Dashboard ringkasan.
- CRUD dasar fasilitas (tambah, ubah, nonaktifkan).
- Pembuatan akun mahasiswa/pengurus HMPS dan penonaktifan akun.
- Pengajuan peminjaman fasilitas, termasuk pilihan individu/HMPS dan rentang waktu.
- Persetujuan/penolakan admin, catatan keputusan, dan pemeriksaan bentrok waktu untuk fasilitas yang sama.
- Pembuatan surat PDF berisi QR Code dan kode verifikasi; verifikasi kode di aplikasi.
- Pencatatan pengembalian dan ekspor laporan CSV.

## Persiapan database
1. Jalankan MySQL melalui XAMPP.
2. Buka phpMyAdmin, impor `database/polmed_space_pass.sql`.
3. Pastikan database `polmed_space_pass` terbentuk.
4. Default koneksi: `localhost:3306`, database `polmed_space_pass`, user `root`, password kosong. Ubah properti sistem jika konfigurasi MySQL berbeda: `-Dpolmed.db.url=... -Dpolmed.db.user=... -Dpolmed.db.password=...`.

## Membuka di NetBeans
1. Ekstrak ZIP.
2. NetBeans > File > Open Project, pilih folder `PolmedSpacePass`.
3. Pastikan JDK 17 tersedia dan Maven mengunduh dependensi dari internet.
4. Jalankan file `id.polmed.spacepass.Main`.
5. Pada login pertama, pilih **Buat Admin Pertama / Setup Akun**, buat username dan password minimal 8 karakter, lalu login.
6. Admin menambahkan data fasilitas dan akun mahasiswa/pengurus melalui menu.

## Aturan penggunaan
- Admin Prodi memiliki akses persetujuan, pengelolaan pengguna, surat digital, dan laporan.
- Mahasiswa/Pengurus HMPS dapat mengajukan dan melihat daftar pengajuan.
- Isi data fasilitas resmi (kode, lokasi, kapasitas, jumlah unit, kategori) berdasarkan inventaris Prodi. Jangan menganggap data contoh sebagai data inventaris resmi.
- Surat hanya dapat diterbitkan untuk status DISETUJUI. QR memuat nomor surat dan kode verifikasi internal aplikasi. Untuk verifikasi publik, aplikasi perlu dipasang pada server/URL institusi.

## Batasan yang perlu diuji sebelum demo/produksi
- Sistem saat ini mengelola satu fasilitas per pengajuan; pengajuan multi-alat perlu pengembangan lanjutan.
- Pemeriksaan bentrok dilakukan pada saat persetujuan dan perlu penguatan transaksi/locking untuk pemakaian multi-admin bersamaan.
- Pengembalian mengubah status pengajuan menjadi SELESAI; skenario pengembalian parsial/multi-item belum didukung.
- Akun awal tidak disertai password bawaan.
- Pastikan seluruh modul diuji di komputer NetBeans dan versi MySQL yang digunakan sebelum presentasi.

## Atribusi AI
Bagian struktur dan implementasi modul GUI/CRUD/peminjaman/dokumen pada paket ini dibantu AI dan perlu dipahami serta diverifikasi oleh pengembang sebelum digunakan sebagai tugas akademik.

## Pembaruan (dibantu AI)
Alur: DIAJUKAN → DISETUJUI → (Serahkan) BERLANGSUNG → (Pengembalian) SELESAI. Bisa DIBATALKAN sebelum diserahkan.

## Poin OOP untuk presentasi
- Abstraksi & inheritance: `Pengguna` (abstract) diturunkan ke `Mahasiswa` dan `AdminProdi`.
- Polimorfisme: `getJenisPengguna()`; `FasilitasController.hitungAktif` memproses daftar `DapatDinonaktifkan` (campuran Pengguna dan Fasilitas) tanpa `instanceof`.
- Interface: `DapatDinonaktifkan`, dipasang hanya pada `Pengguna` dan `Fasilitas` karena keduanya tidak boleh dihapus (dirujuk riwayat peminjaman), hanya dinonaktifkan.
- Enkapsulasi: field `private final` dengan getter.
- Singleton: `KoneksiDB`.
- Pemisahan lapisan: tab Fasilitas → `FasilitasController` → `FasilitasDAO`; peminjaman → `PeminjamanService` (aturan bisnis, transaksi) → database.

## Struktur paket
```
id.polmed.spacepass
├── model        Pengguna (abstract), Mahasiswa, AdminProdi, Fasilitas, KategoriFasilitas, DapatDinonaktifkan (interface), Role, BarisLaporan (record)
├── exception    SpacePassException dan turunannya: DataTidakValid, BentrokJadwal, StatusPengajuan, AksesDitolak
├── basisdata    KoneksiDB (Singleton), UjiKoneksi
├── dao          AutentikasiDAO, FasilitasDAO, LaporanDAO
├── service      PeminjamanService (transaksi), ValidasiPengajuan
├── controller   FasilitasController (validasi, CRUD fasilitas), LaporanController (urut, saring, rekap, ekspor CSV)
├── util         PasswordUtil
├── view         LoginFrame, DashboardFrame, Beranda, Tema, Gradasi
└── Main
```
Skrip basis data: `database/polmed_space_pass.sql`. Class diagram: `docs/class-diagram.png` (sumber: `docs/class-diagram.dot`).

## Menjalankan JAR
```
mvn clean package
java -jar target/polmed-space-pass-1.0.0.jar
```
JAR sudah memuat seluruh pustaka. MySQL harus berjalan dan database sudah diimpor (lihat Persiapan database).

## Pengujian
`mvn test` menjalankan tes JUnit 5: validasi pengajuan (nilai batas waktu, jenis HMPS), PasswordUtil (batas 8 karakter, salt acak, hash rusak), polimorfisme Pengguna, hierarki eksepsi, pengurutan/penyaringan/rekap laporan, serta validasi fasilitas (nilai batas jumlah unit dan kapasitas).

## Design pattern
Singleton pada `KoneksiDB`; alasan dan dua kemungkinan nyata penggunaannya tertulis di komentar kelas tersebut.

## Rincian atribusi AI
- Sebelumnya: struktur dan implementasi modul GUI/CRUD/peminjaman/dokumen (lihat bagian Atribusi AI di atas dan komentar di kodenya).
- Pembaruan terakhir (Claude): keluarga kelas `exception`, `ValidasiPengajuan` (dipindahkan dari `PeminjamanService.ajukan`), `LaporanDAO`, `LaporanController` beserta ekspor laporan memakai `SwingWorker` di `DashboardFrame`, komentar alasan Singleton di `KoneksiDB`, JavaDoc beberapa method, tambahan kelas uji, plugin Maven Shade di `pom.xml`, dan class diagram. Setiap bagian punya komentar atribusi tepat di atas kodenya.

- Pembaruan berikutnya (Claude): interface `DapatDinonaktifkan`, kelas domain `Fasilitas` dan `KategoriFasilitas`, `FasilitasDAO`, `FasilitasController`, `FasilitasControllerTest`, dan perubahan tab Fasilitas di `DashboardFrame` agar tidak menulis SQL. Setiap bagian punya komentar atribusi tepat di atas kodenya.
