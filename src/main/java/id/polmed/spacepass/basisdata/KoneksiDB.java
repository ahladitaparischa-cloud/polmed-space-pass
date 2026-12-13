package id.polmed.spacepass.basisdata;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
