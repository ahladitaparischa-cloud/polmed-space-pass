package id.polmed.spacepass.basisdata;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pintu tunggal ke MySQL.
 *
 * <p>Design pattern: Singleton.
 * <br>Alasan: alamat server, nama pengguna, dan password database harus sama di seluruh aplikasi,
 * jadi dibaca sekali di satu tempat. Tanpa pintu tunggal, tiap DAO bisa membaca pengaturannya
 * sendiri dan satu bagian aplikasi bisa terhubung ke database yang berbeda dari bagian lain.
 * Kelas ini sengaja hanya menyimpan konfigurasi, bukan koneksi, sehingga aman dipakai banyak thread.
 * <br>Dua kemungkinan nyata yang membuatnya perlu:
 * <br>(1) MySQL di komputer demo berbeda dari komputer pengembang, cukup ubah -Dpolmed.db.url
 * (dan user/password) satu kali saat menjalankan JAR;
 * <br>(2) tes yang butuh database terpisah dapat mengarahkan seluruh aplikasi ke database uji
 * hanya dengan mengubah properti yang sama.
 */
// Atribusi AI (Claude): komentar alasan pola Singleton di atas ditulis dengan bantuan AI; kodenya
// sendiri tidak diubah.
public final class KoneksiDB {
    private static final KoneksiDB INSTANCE = new KoneksiDB();

    private final String url = System.getProperty(
            "polmed.db.url",
            "jdbc:mysql://localhost:3306/polmed_space_pass?serverTimezone=Asia/Jakarta&useSSL=false&allowPublicKeyRetrieval=true"
    );
    private final String user = System.getProperty("polmed.db.user", "root");
    private final String password = System.getProperty("polmed.db.password", "");

    private KoneksiDB() {}

    public static KoneksiDB getInstance() {
        return INSTANCE;
    }

    // Setiap operasi DAO memperoleh koneksi sendiri; koneksi bersama tidak dipakai lintas thread.
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
