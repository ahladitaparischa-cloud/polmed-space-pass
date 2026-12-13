package id.polmed.spacepass.service;

import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

/** Aturan bisnis peminjaman, dipisahkan dari tampilan (GUI). Dibuat dengan bantuan AI. */
public class PeminjamanService {

    @FunctionalInterface
    private interface Aksi<T> { T jalankan(Connection c) throws SQLException; }

    private <T> T transaksi(Aksi<T> aksi) throws SQLException {
        try (Connection c = KoneksiDB.getInstance().getConnection()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T hasil = aksi.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public String ajukan(Pengguna u, String jenis, Long hmpsId, String kegiatan, String tujuan,
            String pj, String kontak, long fasilitasId, int jumlah,
            LocalDateTime mulai, LocalDateTime selesai) throws SQLException {
        if (kegiatan.isBlank() || tujuan.isBlank() || pj.isBlank())
            throw new IllegalArgumentException("Kegiatan, tujuan, dan penanggung jawab wajib diisi.");
        if (!selesai.isAfter(mulai) || mulai.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Waktu mulai harus di masa depan dan sebelum waktu selesai.");
        if (jenis.equals("HMPS") && (u.getRole() != Role.PENGURUS_HMPS || hmpsId == null))
            throw new IllegalArgumentException("Pengajuan HMPS hanya untuk Pengurus HMPS.");
        String kode = "PSP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return transaksi(c -> {
            cekStok(c, fasilitasId, jumlah, Timestamp.valueOf(mulai), Timestamp.valueOf(selesai));
            long id;
            try (PreparedStatement s = c.prepareStatement("INSERT INTO peminjaman(kode_pengajuan,pemohon_id,"
                    + "jenis_pengajuan,hmps_id,nama_kegiatan,tujuan,penanggung_jawab,kontak_penanggung_jawab) "
                    + "VALUES(?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                isi(s, kode, u.getId(), jenis, jenis.equals("HMPS") ? hmpsId : null,
                        kegiatan, tujuan, pj, kontak);
                s.executeUpdate();
                ResultSet k = s.getGeneratedKeys();
                k.next();
                id = k.getLong(1);
            }
            ubah(c, "INSERT INTO detail_peminjaman(peminjaman_id,fasilitas_id,jumlah,waktu_mulai,waktu_selesai) "
                    + "VALUES(?,?,?,?,?)", id, fasilitasId, jumlah,
                    Timestamp.valueOf(mulai), Timestamp.valueOf(selesai));
            catat(c, id, u, null, "DIAJUKAN", "Pengajuan dibuat");
            return kode;
        });
    }

    public void putuskan(long id, Pengguna admin, boolean setuju, String catatan) throws SQLException {
        wajibAdmin(admin);
        String baru = setuju ? "DISETUJUI" : "DITOLAK";
        transaksi(c -> {
            if (setuju) {
                try (PreparedStatement s = c.prepareStatement("SELECT fasilitas_id,jumlah,waktu_mulai,"
                        + "waktu_selesai FROM detail_peminjaman WHERE peminjaman_id=?")) {
                    isi(s, id);
                    ResultSet r = s.executeQuery();
                    while (r.next())
                        cekStok(c, r.getLong(1), r.getInt(2), r.getTimestamp(3), r.getTimestamp(4));
                }
            }
            pindah(c, id, admin, "DIAJUKAN", baru, catatan);
            ubah(c, "INSERT INTO persetujuan(peminjaman_id,admin_id,keputusan,catatan) VALUES(?,?,?,?)",
                    id, admin.getId(), baru, catatan);
            return null;
        });
    }

    public void batalkan(long id, Pengguna u) throws SQLException {
        transaksi(c -> {
            try (PreparedStatement s = c.prepareStatement(
                    "SELECT pemohon_id,status FROM peminjaman WHERE id=? FOR UPDATE")) {
                isi(s, id);
                ResultSet r = s.executeQuery();
                if (!r.next() || (u.getRole() != Role.ADMIN_PRODI && r.getLong(1) != u.getId()))
                    throw new SQLException("Pengajuan tidak dapat diakses.");
                String lama = r.getString(2);
                if (!lama.equals("DIAJUKAN") && !lama.equals("DISETUJUI"))
                    throw new SQLException("Status " + lama + " tidak bisa dibatalkan.");
                pindah(c, id, u, lama, "DIBATALKAN", "Dibatalkan");
            }
            ubah(c, "UPDATE surat_digital SET status='DIBATALKAN' WHERE peminjaman_id=?", id);
            return null;
        });
    }

    public void serahkan(long id, Pengguna admin) throws SQLException {
        wajibAdmin(admin);
        transaksi(c -> {
            pindah(c, id, admin, "DISETUJUI", "BERLANGSUNG", "Fasilitas diserahkan");
            return null;
        });
    }

    /** Mengunci baris fasilitas agar dua admin tidak menyetujui stok yang sama. */
    private void cekStok(Connection c, long fasilitas, int jumlah, Timestamp mulai, Timestamp selesai)
            throws SQLException {
        int stok;
        try (PreparedStatement s = c.prepareStatement("SELECT jumlah_unit FROM fasilitas "
                + "WHERE id=? AND status_aktif=1 AND kondisi='BAIK' FOR UPDATE")) {
            isi(s, fasilitas);
            ResultSet r = s.executeQuery();
            if (!r.next()) throw new SQLException("Fasilitas tidak tersedia.");
            stok = r.getInt(1);
        }
        try (PreparedStatement s = c.prepareStatement("SELECT COALESCE(SUM(d.jumlah),0) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.id=d.peminjaman_id WHERE p.status IN ('DISETUJUI','BERLANGSUNG') "
                + "AND d.fasilitas_id=? AND d.waktu_mulai<? AND d.waktu_selesai>?")) {
            isi(s, fasilitas, selesai, mulai);
            ResultSet r = s.executeQuery();
            r.next();
            int sisa = stok - r.getInt(1);
            if (jumlah < 1 || jumlah > sisa)
                throw new SQLException("Jadwal bentrok atau jumlah melebihi stok. Sisa unit: " + Math.max(sisa, 0));
        }
    }

    private void pindah(Connection c, long id, Pengguna u, String lama, String baru, String ket)
            throws SQLException {
        if (ubah(c, "UPDATE peminjaman SET status=? WHERE id=? AND status=?", baru, id, lama) == 0)
            throw new SQLException("Hanya pengajuan berstatus " + lama + " yang bisa diproses.");
        catat(c, id, u, lama, baru, ket);
    }

    private void catat(Connection c, long id, Pengguna u, String lama, String baru, String ket)
            throws SQLException {
        ubah(c, "INSERT INTO riwayat_status(peminjaman_id,pengguna_id,status_sebelumnya,status_baru,keterangan) "
                + "VALUES(?,?,?,?,?)", id, u.getId(), lama, baru, ket);
    }

    private static void isi(PreparedStatement s, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) s.setObject(i + 1, nilai[i]);
    }

    private static int ubah(Connection c, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            isi(s, nilai);
            return s.executeUpdate();
        }
    }

    private static void wajibAdmin(Pengguna u) {
        if (u.getRole() != Role.ADMIN_PRODI) throw new SecurityException("Khusus Admin Prodi.");
    }
}
