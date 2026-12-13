package id.polmed.spacepass.model;

/**
 * Data yang tidak boleh dihapus, hanya dinonaktifkan.
 *
 * <p>Alasan: pengguna dan fasilitas dirujuk oleh riwayat peminjaman lewat kunci asing, jadi
 * menghapus barisnya akan merusak riwayat atau ditolak MySQL. Dengan satu kontrak ini, kode yang
 * hanya perlu tahu "masih aktif atau tidak" (misalnya penghitung di FasilitasController) bekerja
 * pada Pengguna maupun Fasilitas tanpa memeriksa tipe satu per satu.
 *
 * <p>Interface ini hanya dipasang pada dua kelas yang memang punya status aktif di basis data
 * (Pengguna dan Fasilitas), bukan pada semua kelas model.
 */
// Atribusi AI (Claude): interface ini dibuat dengan bantuan AI untuk memenuhi syarat interface
// yang dipakai sekurang-kurangnya dua kelas.
public interface DapatDinonaktifkan {

    /** @return true bila data masih boleh dipakai; false bila sudah dinonaktifkan */
    boolean isAktif();

    /** Teks status untuk ditampilkan di tabel. */
    default String labelStatus() {
        return isAktif() ? "Ya" : "Tidak";
    }
}
