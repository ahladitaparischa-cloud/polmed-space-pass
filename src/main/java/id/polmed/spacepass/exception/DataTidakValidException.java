package id.polmed.spacepass.exception;

/** Masukan pengguna tidak memenuhi aturan, misalnya kolom kosong atau rentang waktu terbalik. */
public class DataTidakValidException extends SpacePassException {
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
