CREATE DATABASE IF NOT EXISTS polmed_space_pass
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE polmed_space_pass;
DROP TABLE IF EXISTS riwayat_status;
DROP TABLE IF EXISTS pengembalian;
DROP TABLE IF EXISTS surat_digital;
DROP TABLE IF EXISTS persetujuan;
DROP TABLE IF EXISTS detail_peminjaman;
DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS fasilitas;
DROP TABLE IF EXISTS kategori_fasilitas;
DROP TABLE IF EXISTS keanggotaan_hmps;
DROP TABLE IF EXISTS hmps;
DROP TABLE IF EXISTS pengguna;
DROP TABLE IF EXISTS program_studi;

CREATE TABLE program_studi (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  kode VARCHAR(10) NOT NULL UNIQUE,
  nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

INSERT INTO program_studi(kode,nama) VALUES
('TRPL','Teknologi Rekayasa Perangkat Lunak'),
('TRMG','Teknologi Rekayasa Multimedia Grafis'),
('CE','Computer Engineering'),
('MI','Manajemen Informatika');

CREATE TABLE pengguna (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  login_id VARCHAR(50) NOT NULL UNIQUE,
  nim VARCHAR(30) UNIQUE,
  nama VARCHAR(120) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  email VARCHAR(120),
  tahun_masuk YEAR,
  status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
  role ENUM('MAHASISWA','PENGURUS_HMPS','ADMIN_PRODI') NOT NULL,
  program_studi_id BIGINT,
  dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pengguna_prodi FOREIGN KEY(program_studi_id)
    REFERENCES program_studi(id),
  CONSTRAINT chk_pengguna_nim CHECK (
    (role='ADMIN_PRODI' AND nim IS NULL) OR
    (role<>'ADMIN_PRODI' AND nim IS NOT NULL)
  )
) ENGINE=InnoDB;

CREATE TABLE hmps (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  kode VARCHAR(20) NOT NULL UNIQUE,
  nama VARCHAR(120) NOT NULL,
  program_studi_id BIGINT NOT NULL,
  status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
  FOREIGN KEY(program_studi_id) REFERENCES program_studi(id)
) ENGINE=InnoDB;

INSERT INTO hmps(kode,nama,program_studi_id)
SELECT 'HMPS-TRPL','HMPS TRPL',id FROM program_studi WHERE kode='TRPL';
INSERT INTO hmps(kode,nama,program_studi_id)
SELECT 'HMPS-TRMG','HMPS TRMG',id FROM program_studi WHERE kode='TRMG';
INSERT INTO hmps(kode,nama,program_studi_id)
SELECT 'HMPS-CE','HMPS CE',id FROM program_studi WHERE kode='CE';
INSERT INTO hmps(kode,nama,program_studi_id)
SELECT 'HMPS-MI','HMPS MI',id FROM program_studi WHERE kode='MI';

CREATE TABLE keanggotaan_hmps (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id BIGINT NOT NULL,
  hmps_id BIGINT NOT NULL,
  jabatan VARCHAR(80) NOT NULL,
  tanggal_mulai DATE,
  tanggal_selesai DATE,
  status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
  UNIQUE KEY uq_anggota_hmps(pengguna_id,hmps_id),
  FOREIGN KEY(pengguna_id) REFERENCES pengguna(id),
  FOREIGN KEY(hmps_id) REFERENCES hmps(id)
) ENGINE=InnoDB;

CREATE TABLE kategori_fasilitas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL UNIQUE,
  jenis ENUM('ALAT','RUANG') NOT NULL,
  deskripsi TEXT
) ENGINE=InnoDB;

INSERT INTO kategori_fasilitas(nama,jenis,deskripsi) VALUES
('Komputer dan Perangkat','ALAT','Komputer dan perangkat pendukung'),
('Perangkat Jaringan','ALAT','Kabel, router, switch dan perangkat jaringan'),
('Elektronika','ALAT','Komponen dan alat praktikum elektronika'),
('Multimedia dan Desain','ALAT','Kamera, tripod, pen tablet dan perangkat multimedia'),
('Peralatan Studio','ALAT','Peralatan pendukung studio multimedia'),
('Laboratorium Komputer','RUANG','Ruang laboratorium komputer'),
('Studio Multimedia','RUANG','Ruang studio multimedia'),
('Ruang Kelas','RUANG','Ruang kelas Gedung N');

CREATE TABLE fasilitas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  kode VARCHAR(40) NOT NULL UNIQUE,
  nama VARCHAR(150) NOT NULL,
  kategori_id BIGINT NOT NULL,
  program_studi_id BIGINT,
  jenis ENUM('ALAT','RUANG') NOT NULL,
  lokasi VARCHAR(150) NOT NULL,
  jumlah_unit INT NOT NULL DEFAULT 1,
  kapasitas INT,
  kondisi ENUM('BAIK','RUSAK','PERAWATAN') NOT NULL DEFAULT 'BAIK',
  keterangan TEXT,
  status_aktif BOOLEAN NOT NULL DEFAULT TRUE,
  dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(kategori_id) REFERENCES kategori_fasilitas(id),
  FOREIGN KEY(program_studi_id) REFERENCES program_studi(id),
  CHECK(jumlah_unit>0),
  CHECK(kapasitas IS NULL OR kapasitas>0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  kode_pengajuan VARCHAR(40) NOT NULL UNIQUE,
  pemohon_id BIGINT NOT NULL,
  jenis_pengajuan ENUM('INDIVIDU','HMPS') NOT NULL,
  hmps_id BIGINT,
  nama_kegiatan VARCHAR(180) NOT NULL,
  tujuan TEXT NOT NULL,
  penanggung_jawab VARCHAR(120) NOT NULL,
  kontak_penanggung_jawab VARCHAR(30),
  tanggal_pengajuan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status ENUM('DIAJUKAN','DISETUJUI','DITOLAK','DIBATALKAN','BERLANGSUNG','SELESAI')
    NOT NULL DEFAULT 'DIAJUKAN',
  FOREIGN KEY(pemohon_id) REFERENCES pengguna(id),
  FOREIGN KEY(hmps_id) REFERENCES hmps(id),
  CHECK((jenis_pengajuan='INDIVIDU' AND hmps_id IS NULL) OR
        (jenis_pengajuan='HMPS' AND hmps_id IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  peminjaman_id BIGINT NOT NULL,
  fasilitas_id BIGINT NOT NULL,
  jumlah INT NOT NULL DEFAULT 1,
  waktu_mulai DATETIME NOT NULL,
  waktu_selesai DATETIME NOT NULL,
  catatan TEXT,
  FOREIGN KEY(peminjaman_id) REFERENCES peminjaman(id),
  FOREIGN KEY(fasilitas_id) REFERENCES fasilitas(id),
  CHECK(jumlah>0),
  CHECK(waktu_selesai>waktu_mulai)
) ENGINE=InnoDB;

CREATE INDEX idx_detail_fasilitas_waktu
ON detail_peminjaman(fasilitas_id,waktu_mulai,waktu_selesai);

CREATE TABLE persetujuan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  peminjaman_id BIGINT NOT NULL,
  admin_id BIGINT NOT NULL,
  keputusan ENUM('DISETUJUI','DITOLAK') NOT NULL,
  catatan TEXT,
  waktu_keputusan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(peminjaman_id) REFERENCES peminjaman(id),
  FOREIGN KEY(admin_id) REFERENCES pengguna(id)
) ENGINE=InnoDB;

CREATE TABLE surat_digital (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  peminjaman_id BIGINT NOT NULL UNIQUE,
  nomor_surat VARCHAR(80) NOT NULL UNIQUE,
  kode_verifikasi VARCHAR(100) NOT NULL UNIQUE,
  lokasi_file_pdf VARCHAR(255),
  diterbitkan_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  berlaku_sampai DATETIME,
  status ENUM('AKTIF','KEDALUWARSA','DIBATALKAN') NOT NULL DEFAULT 'AKTIF',
  FOREIGN KEY(peminjaman_id) REFERENCES peminjaman(id)
) ENGINE=InnoDB;

CREATE TABLE pengembalian (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  detail_peminjaman_id BIGINT NOT NULL UNIQUE,
  petugas_id BIGINT NOT NULL,
  waktu_pengembalian TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  kondisi_sebelum VARCHAR(50),
  kondisi_sesudah ENUM('BAIK','RUSAK','TIDAK_LENGKAP') NOT NULL,
  catatan TEXT,
  FOREIGN KEY(detail_peminjaman_id) REFERENCES detail_peminjaman(id),
  FOREIGN KEY(petugas_id) REFERENCES pengguna(id)
) ENGINE=InnoDB;

CREATE TABLE riwayat_status (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  peminjaman_id BIGINT NOT NULL,
  pengguna_id BIGINT NOT NULL,
  status_sebelumnya VARCHAR(30),
  status_baru VARCHAR(30) NOT NULL,
  keterangan TEXT,
  waktu_perubahan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY(peminjaman_id) REFERENCES peminjaman(id),
  FOREIGN KEY(pengguna_id) REFERENCES pengguna(id)
) ENGINE=InnoDB;

-- Catatan: akun Admin Prodi pertama dibuat melalui tombol Setup Admin pada layar login.
-- Pengguna dan fasilitas dapat ditambahkan melalui menu aplikasi setelah login.
CREATE INDEX idx_peminjaman_status ON peminjaman(status);
CREATE INDEX idx_pengguna_role ON pengguna(role,status_aktif);
