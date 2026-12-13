
package id.polmed.spacepass.basisdata;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class UjiKoneksi {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("   UJI KONEKSI POLMED SPACE PASS");
        System.out.println("================================");

        try (Connection koneksi =
                KoneksiDB.getInstance().getConnection()) {

            if (koneksi != null && !koneksi.isClosed()) {

                DatabaseMetaData meta =
                        koneksi.getMetaData();

                System.out.println("Koneksi database BERHASIL!");
                System.out.println("Database : "
                        + koneksi.getCatalog());
                System.out.println("MySQL    : "
                        + meta.getDatabaseProductVersion());
                System.out.println("Driver   : "
                        + meta.getDriverVersion());
            }

        } catch (SQLException e) {

            System.out.println("Koneksi database GAGAL!");
            System.out.println("Pesan: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("================================");
    }
}
