package id.polmed.spacepass.service;

import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.model.Pengguna;
import id.polmed.spacepass.model.Role;
import java.time.LocalDateTime;

/**
 * Pemeriksaan masukan pengajuan yang tidak memerlukan basis data.
 *
 * <p>Dipisahkan dari PeminjamanService supaya aturannya dapat diuji dengan JUnit tanpa MySQL.
 * Waktu "sekarang" diberikan dari luar, bukan dibaca di dalam, agar nilai batas (tepat saat ini)
 * bisa diuji secara pasti.
 */
// Atribusi AI (Claude): kelas ini hasil memindahkan tiga blok validasi dari PeminjamanService.ajukan
// agar bisa diuji; isi aturannya tidak diubah.
public final class ValidasiPengajuan {
    private ValidasiPengajuan() {}

    /**
     * Memeriksa masukan pengajuan sebelum transaksi dimulai.
     *
     * <p>Aturan yang tidak terlihat dari namanya: waktu mulai yang tepat sama dengan {@code sekarang}
     * masih diterima, tetapi waktu selesai yang sama dengan waktu mulai ditolak (durasi nol). Pengajuan
     * berjenis "HMPS" hanya sah untuk Pengurus HMPS yang membawa id HMPS.
     *
     * @throws DataTidakValidException bila ada kolom kosong, rentang waktu salah, atau jenis HMPS tidak sah
     */
    public static void periksa(Pengguna pemohon, String jenis, Long hmpsId, String kegiatan,
                               String tujuan, String penanggungJawab,
                               LocalDateTime mulai, LocalDateTime selesai, LocalDateTime sekarang) {
        if (kegiatan.isBlank() || tujuan.isBlank() || penanggungJawab.isBlank())
            throw new DataTidakValidException("Kegiatan, tujuan, dan penanggung jawab wajib diisi.");
        if (!selesai.isAfter(mulai) || mulai.isBefore(sekarang))
            throw new DataTidakValidException("Waktu mulai harus di masa depan dan sebelum waktu selesai.");
        if (jenis.equals("HMPS") && (pemohon.getRole() != Role.PENGURUS_HMPS || hmpsId == null))
            throw new DataTidakValidException("Pengajuan HMPS hanya untuk Pengurus HMPS.");
    }
}
