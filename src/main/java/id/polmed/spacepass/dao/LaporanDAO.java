package id.polmed.spacepass.dao;

import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.model.BarisLaporan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Mengambil data laporan peminjaman dari basis data. */
// Atribusi AI (Claude): kelas ini dibuat dengan bantuan AI; isinya memindahkan query laporan yang
// sebelumnya tertulis langsung di DashboardFrame ke lapisan DAO.
public class LaporanDAO {

    /**
     * Mengambil seluruh pengajuan beserta nama pemohonnya, tanpa urutan tertentu.
     * Pengurutan sengaja dilakukan di LaporanController agar aturannya bisa diuji tanpa MySQL.
     */
    public List<BarisLaporan> semua() throws SQLException {
        String sql = "SELECT p.kode_pengajuan,u.nama,p.nama_kegiatan,p.status,p.tanggal_pengajuan "
                + "FROM peminjaman p JOIN pengguna u ON u.id=p.pemohon_id";
        List<BarisLaporan> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement(sql);
             ResultSet r = s.executeQuery()) {
            while (r.next()) {
                Timestamp t = r.getTimestamp(5);
                hasil.add(new BarisLaporan(r.getString(1), r.getString(2), r.getString(3),
                        r.getString(4), t == null ? null : t.toLocalDateTime()));
            }
        }
        return hasil;
    }
}
