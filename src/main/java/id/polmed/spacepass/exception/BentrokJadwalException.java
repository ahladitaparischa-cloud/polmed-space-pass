package id.polmed.spacepass.exception;

/** Fasilitas tidak tersedia, jadwalnya bentrok, atau jumlah yang diminta melebihi sisa unit. */
public class BentrokJadwalException extends SpacePassException {
    public BentrokJadwalException(String pesan) {
        super(pesan);
    }
}
