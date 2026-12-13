package id.polmed.spacepass.exception;

/** Pengajuan tidak berada pada status yang boleh diproses, misalnya membatalkan pengajuan yang sudah selesai. */
public class StatusPengajuanException extends SpacePassException {
    public StatusPengajuanException(String pesan) {
        super(pesan);
    }
}
