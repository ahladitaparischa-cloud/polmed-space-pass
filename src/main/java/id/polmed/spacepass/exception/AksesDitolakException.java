package id.polmed.spacepass.exception;

/** Pengguna mencoba melakukan sesuatu yang bukan haknya, misalnya mahasiswa menyetujui pengajuan. */
public class AksesDitolakException extends SpacePassException {
    public AksesDitolakException(String pesan) {
        super(pesan);
    }
}
