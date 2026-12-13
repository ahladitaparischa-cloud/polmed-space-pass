# Polmed Space Pass

Aplikasi desktop Java Swing untuk pengelolaan peminjaman fasilitas, laboratorium, studio, dan ruang Gedung N Politeknik Negeri Medan.

## Deskripsi

Polmed Space Pass dipakai mahasiswa dan pengurus HMPS untuk mengajukan peminjaman alat atau ruang, dan oleh admin prodi untuk memutuskan pengajuan itu.

Sebelum ada aplikasi ini, peminjaman membutuhkan pencatatan pengajuan, pemeriksaan jadwal yang bentrok, persetujuan, dan surat izin yang dikerjakan terpisah. Aplikasi ini menyatukan alurnya: pengajuan, persetujuan admin, penerbitan surat PDF ber-QR, hingga pengembalian dan laporan.

Teknologi: Java 17, Maven, Swing, MySQL/JDBC, PDFBox 3 (surat PDF), ZXing (QR Code), JUnit 5.

## Fitur

- Login NIM/username dengan password PBKDF2, dan setup admin pertama lewat tombol **Buat Admin Pertama / Setup Akun** (hanya bisa dipakai bila belum ada akun admin).
- Dashboard ringkasan.
- CRUD fasilitas (tambah, ubah, nonaktifkan) lewat `FasilitasController` dan `FasilitasDAO`, dengan validasi jumlah unit dan kapasitas.
- Pembuatan akun mahasiswa/pengurus HMPS dan penonaktifan akun.
- Pengajuan peminjaman individu atau HMPS dengan rentang waktu.
- Persetujuan atau penolakan admin dengan catatan keputusan, serta pemeriksaan bentrok jadwal pada fasilitas yang sama.
- Alur status: DIAJUKAN → DISETUJUI → BERLANGSUNG → SELESAI (bisa DIBATALKAN sebelum diserahkan).
- Surat persetujuan PDF dengan QR Code dan kode verifikasi; kode dapat diverifikasi di aplikasi.
- Pencatatan pengembalian dan ekspor laporan CSV (dijalankan di `SwingWorker` agar tampilan tidak macet).

## Cara Menjalankan

Prasyarat: JDK 17 dan MySQL (misalnya lewat XAMPP).

1. Jalankan MySQL, buka phpMyAdmin, lalu impor `database/polmed_space_pass.sql` hingga database `polmed_space_pass` terbentuk.
2. Jalankan aplikasi dengan salah satu cara:
   - **Dari JAR**: unduh `polmed-space-pass-1.0.0.jar` dari halaman Releases, lalu `java -jar polmed-space-pass-1.0.0.jar`.
   - **Dari kode**: `mvn clean package`, lalu `java -jar target/polmed-space-pass-1.0.0.jar`. Atau buka folder proyek di NetBeans (File > Open Project) dan jalankan `id.polmed.spacepass.Main`.
3. Pada login pertama, pilih **Buat Admin Pertama / Setup Akun**, buat username dan password minimal 8 karakter, lalu login.
4. Admin menambahkan data fasilitas dan akun mahasiswa/pengurus lewat menu.

Koneksi bawaan: `localhost:3306`, database `polmed_space_pass`, user `root`, password kosong. Bila berbeda, tambahkan `-Dpolmed.db.url=... -Dpolmed.db.user=... -Dpolmed.db.password=...` pada perintah `java`.

## Struktur Paket

```
id.polmed.spacepass
  model        Pengguna (abstract), Mahasiswa, AdminProdi, Fasilitas, KategoriFasilitas,
               DapatDinonaktifkan (interface), Role (enum), BarisLaporan (record)
  exception    SpacePassException dan turunannya: DataTidakValid, BentrokJadwal,
               StatusPengajuan, AksesDitolak
  basisdata    KoneksiDB (Singleton), UjiKoneksi
  dao          AutentikasiDAO, FasilitasDAO, LaporanDAO
  service      PeminjamanService (transaksi), ValidasiPengajuan
  controller   FasilitasController (validasi, CRUD fasilitas),
               LaporanController (urut, saring, rekap, ekspor CSV)
  util         PasswordUtil
  view         LoginFrame, DashboardFrame, Beranda, Tema, Gradasi
  Main
```

Skrip basis data: `database/polmed_space_pass.sql`. Class diagram: `docs/class-diagram.png` (sumber: `docs/class-diagram.dot`).

## Atribusi AI

Sebagian kode proyek ini dibantu AI generatif (Claude). Bagian yang dibantu AI diberi komentar atribusi tepat di atas kodenya, dan perlu dipahami serta diverifikasi oleh pengembang.

- **Tahap awal**: struktur dan implementasi modul GUI, CRUD, peminjaman, dan dokumen surat.
- **Pembaruan kedua**: keluarga kelas `exception`, `ValidasiPengajuan` (dipindahkan dari `PeminjamanService.ajukan`), `LaporanDAO`, `LaporanController` beserta ekspor laporan memakai `SwingWorker` di `DashboardFrame`, komentar alasan Singleton di `KoneksiDB`, JavaDoc beberapa method, tambahan kelas uji, plugin Maven Shade di `pom.xml`, dan class diagram.
- **Pembaruan ketiga**: interface `DapatDinonaktifkan`, kelas domain `Fasilitas` dan `KategoriFasilitas`, `FasilitasDAO`, `FasilitasController`, `FasilitasControllerTest`, dan perubahan tab Fasilitas di `DashboardFrame` agar tidak menulis SQL.

## Catatan Rancangan

- **Pewarisan dan polimorfisme**: `Pengguna` (abstract) diturunkan ke `Mahasiswa` dan `AdminProdi` yang meng-override `getJenisPengguna()`. `FasilitasController.hitungAktif` memproses daftar `DapatDinonaktifkan` (campuran Pengguna dan Fasilitas) tanpa `instanceof`.
- **Interface**: `DapatDinonaktifkan` hanya dipasang pada `Pengguna` dan `Fasilitas`, karena keduanya dirujuk riwayat peminjaman sehingga tidak boleh dihapus, hanya dinonaktifkan.
- **Design pattern**: Singleton pada `KoneksiDB`; alasan dan dua kemungkinan nyata penggunaannya tertulis di komentar kelas tersebut.
- **Pemisahan lapisan**: tab Fasilitas → `FasilitasController` → `FasilitasDAO`; peminjaman → `PeminjamanService` (aturan bisnis, transaksi) → basis data.
- **Pengujian**: `mvn test` menjalankan 24 tes JUnit 5 (validasi pengajuan dan nilai batas waktu, `PasswordUtil`, polimorfisme `Pengguna`, hierarki eksepsi, pengurutan/penyaringan/rekap laporan, validasi fasilitas).

## Batasan

- Satu pengajuan mengelola satu fasilitas; pengajuan multi-alat belum didukung.
- Pemeriksaan bentrok dilakukan saat persetujuan; pemakaian multi-admin bersamaan memerlukan penguatan transaksi.
- Pengembalian mengubah status menjadi SELESAI; pengembalian parsial belum didukung.
- Akun awal tidak disertai password bawaan.
- Data fasilitas contoh bukan data inventaris resmi Prodi.