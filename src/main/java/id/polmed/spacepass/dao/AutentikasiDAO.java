package id.polmed.spacepass.dao;

import id.polmed.spacepass.basisdata.KoneksiDB;
import id.polmed.spacepass.model.*;
import id.polmed.spacepass.util.PasswordUtil;
import java.sql.*;

public class AutentikasiDAO {
    /**
     * Memeriksa login.
     *
     * <p>Mengembalikan {@code null} (bukan melempar eksepsi) untuk tiga keadaan yang sengaja tidak
     * dibedakan: akun tidak ada, akun nonaktif, dan password salah. Dengan begitu pesan di layar login
     * tidak membocorkan apakah sebuah NIM/username terdaftar.
     *
     * @return {@link AdminProdi} atau {@link Mahasiswa} sesuai peran, atau {@code null} bila login gagal
     * @throws SQLException bila basis data tidak dapat dihubungi
     */
    public Pengguna login(String nimAtauUsername, String password) throws SQLException {
        String sql = """
            SELECT p.id, p.login_id, p.nim, p.nama, p.password_hash,
                   p.role, p.status_aktif, ps.kode AS kode_prodi
            FROM pengguna p
            LEFT JOIN program_studi ps ON ps.id = p.program_studi_id
            WHERE p.login_id = ?
            """;

        try (Connection c = KoneksiDB.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nimAtauUsername);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("status_aktif")
                        || !PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return null;
                }

                Role role = Role.valueOf(rs.getString("role"));
                long id = rs.getLong("id");
                String loginId = rs.getString("login_id");
                String nama = rs.getString("nama");

                if (role == Role.ADMIN_PRODI) {
                    return new AdminProdi(id, loginId, nama, true);
                }
                return new Mahasiswa(id, rs.getString("nim"), nama,
                        rs.getString("kode_prodi"), role, true);
            }
        }
    }
}
