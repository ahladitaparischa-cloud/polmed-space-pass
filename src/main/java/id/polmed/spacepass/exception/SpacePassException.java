package id.polmed.spacepass.exception;

/**
 * Induk semua kesalahan aturan bisnis Polmed Space Pass.
 *
 * <p>Sengaja turunan {@link RuntimeException}: kesalahan ini muncul di tengah transaksi basis data
 * (lihat PeminjamanService), dan transaksi hanya perlu melakukan rollback lalu meneruskannya ke
 * tampilan. Pesan di dalamnya selalu ditulis untuk pengguna awam, bukan untuk programmer, karena
 * tampilan menampilkannya apa adanya di kotak dialog.
 */
// Atribusi AI (Claude): keluarga kelas eksepsi (SpacePassException dan empat turunannya) dibuat
// dengan bantuan AI untuk memenuhi syarat penanganan eksepsi proyek mandiri.
public class SpacePassException extends RuntimeException {
    public SpacePassException(String pesan) {
        super(pesan);
    }
}
