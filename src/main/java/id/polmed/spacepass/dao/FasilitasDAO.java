package id.polmed.spacepass.dao;

import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.model.Fasilitas;
import id.polmed.spacepass.model.KategoriFasilitas;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Akses tabel fasilitas dan kategori_fasilitas. Semua query memakai PreparedStatement. */
// Atribusi AI (Claude): kelas ini dibuat dengan bantuan AI; isinya memindahkan query CRUD fasilitas
// yang sebelumnya tertulis langsung di DashboardFrame ke lapisan DAO.
public class FasilitasDAO {

    private static final String PILIH = "SELECT f.id,f.kode,f.nama,f.jenis,f.kategori_id,k.nama,k.jenis,"
            + "f.lokasi,f.jumlah_unit,f.kapasitas,f.kondisi,f.status_aktif "
            + "FROM fasilitas f JOIN kategori_fasilitas k ON k.id=f.kategori_id ";

    /** Seluruh fasilitas, termasuk yang nonaktif, dengan yang terbaru di atas. */
    public List<Fasilitas> semua() throws SQLException {
        List<Fasilitas> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement(PILIH + "ORDER BY f.id DESC");
             ResultSet r = s.executeQuery()) {
            while (r.next()) hasil.add(petakan(r));
        }
        return hasil;
    }

    /** @return fasilitas dengan id tersebut, atau kosong bila tidak ada */
    public Optional<Fasilitas> cari(long id) throws SQLException {
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement(PILIH + "WHERE f.id=?")) {
            s.setLong(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(petakan(r)) : Optional.empty();
            }
        }
    }

    public List<KategoriFasilitas> semuaKategori() throws SQLException {
        List<KategoriFasilitas> hasil = new ArrayList<>();
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement("SELECT id,nama,jenis FROM kategori_fasilitas ORDER BY nama");
             ResultSet r = s.executeQuery()) {
            while (r.next()) hasil.add(new KategoriFasilitas(r.getLong(1), r.getString(2), r.getString(3)));
        }
        return hasil;
    }

    /** Menambah fasilitas bila id-nya 0, selain itu mengubah fasilitas dengan id tersebut. */
    public void simpan(Fasilitas f) throws SQLException {
        boolean baru = f.getId() == 0;
        String sql = baru
                ? "INSERT INTO fasilitas(kode,nama,jenis,kategori_id,lokasi,jumlah_unit,kapasitas,kondisi) VALUES(?,?,?,?,?,?,?,?)"
                : "UPDATE fasilitas SET kode=?,nama=?,jenis=?,kategori_id=?,lokasi=?,jumlah_unit=?,kapasitas=?,kondisi=? WHERE id=?";
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, f.getKode());
            s.setString(2, f.getNama());
            s.setString(3, f.getJenis());
            s.setLong(4, f.getKategori().getId());
            s.setString(5, f.getLokasi());
            s.setInt(6, f.getJumlahUnit());
            if (f.getKapasitas() == null) s.setNull(7, Types.INTEGER);
            else s.setInt(7, f.getKapasitas());
            s.setString(8, f.getKondisi());
            if (!baru) s.setLong(9, f.getId());
            s.executeUpdate();
        }
    }

    /** Fasilitas tidak dihapus karena riwayat peminjaman merujuknya. */
    public void nonaktifkan(long id) throws SQLException {
        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement s = c.prepareStatement("UPDATE fasilitas SET status_aktif=0 WHERE id=?")) {
            s.setLong(1, id);
            s.executeUpdate();
        }
    }

    private Fasilitas petakan(ResultSet r) throws SQLException {
        KategoriFasilitas k = new KategoriFasilitas(r.getLong(5), r.getString(6), r.getString(7));
        int kap = r.getInt(10);
        Integer kapasitas = r.wasNull() ? null : kap;
        return new Fasilitas(r.getLong(1), r.getString(2), r.getString(3), r.getString(4), k,
                r.getString(8), r.getInt(9), kapasitas, r.getString(11), r.getBoolean(12));
    }
}
