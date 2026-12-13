package id.polmed.spacepass.service;

import static org.junit.jupiter.api.Assertions.*;

import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.exception.SpacePassException;
import id.polmed.spacepass.model.AdminProdi;
import id.polmed.spacepass.model.Mahasiswa;
import id.polmed.spacepass.model.Pengguna;
import id.polmed.spacepass.model.Role;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

// Atribusi AI (Claude): seluruh kelas uji ini dibuat dengan bantuan AI untuk menguji aturan validasi
// pengajuan, termasuk nilai batas waktu dan keadaan gagal.
class ValidasiPengajuanTest {
    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 12, 14, 9, 0, 0);
    private final Pengguna mahasiswa = new Mahasiswa(1, "2505181105", "Contoh", "TRPL", Role.MAHASISWA, true);
    private final Pengguna pengurus = new Mahasiswa(2, "2505181106", "Pengurus", "TRPL", Role.PENGURUS_HMPS, true);

    private void periksa(Pengguna u, String jenis, Long hmps, String kegiatan,
                         LocalDateTime mulai, LocalDateTime selesai) {
        ValidasiPengajuan.periksa(u, jenis, hmps, kegiatan, "Praktikum", "Budi", mulai, selesai, SEKARANG);
    }

    @Test
    void pengajuanLengkapDanWaktuBenarLolos() {
        assertDoesNotThrow(() -> periksa(mahasiswa, "INDIVIDU", null, "Rapat",
                SEKARANG.plusDays(1), SEKARANG.plusDays(1).plusHours(2)));
    }

    // Nilai batas: waktu mulai tepat sama dengan "sekarang" masih diterima.
    @Test
    void mulaiTepatSekarangMasihDiterima() {
        assertDoesNotThrow(() -> periksa(mahasiswa, "INDIVIDU", null, "Rapat",
                SEKARANG, SEKARANG.plusMinutes(1)));
    }

    // Nilai batas: mulai satu detik sebelum "sekarang" ditolak.
    @Test
    void mulaiSatuDetikDiMasaLaluDitolak() {
        DataTidakValidException e = assertThrows(DataTidakValidException.class, () ->
                periksa(mahasiswa, "INDIVIDU", null, "Rapat",
                        SEKARANG.minusSeconds(1), SEKARANG.plusHours(1)));
        assertTrue(e.getMessage().contains("masa depan"));
    }

    // Nilai batas: durasi nol (selesai sama dengan mulai) ditolak.
    @Test
    void selesaiSamaDenganMulaiDitolak() {
        LocalDateTime t = SEKARANG.plusDays(1);
        assertThrows(DataTidakValidException.class,
                () -> periksa(mahasiswa, "INDIVIDU", null, "Rapat", t, t));
    }

    // Keadaan gagal: kolom wajib kosong.
    @Test
    void kegiatanKosongDitolak() {
        assertThrows(DataTidakValidException.class, () -> periksa(mahasiswa, "INDIVIDU", null, "   ",
                SEKARANG.plusDays(1), SEKARANG.plusDays(1).plusHours(1)));
    }

    // Keadaan gagal: mahasiswa biasa tidak boleh mengajukan atas nama HMPS.
    @Test
    void jenisHmpsHanyaUntukPengurusHmpsDenganIdHmps() {
        LocalDateTime m = SEKARANG.plusDays(1);
        LocalDateTime s = m.plusHours(1);
        assertThrows(DataTidakValidException.class, () -> periksa(mahasiswa, "HMPS", 7L, "Rapat", m, s));
        assertThrows(DataTidakValidException.class, () -> periksa(pengurus, "HMPS", null, "Rapat", m, s));
        assertDoesNotThrow(() -> periksa(pengurus, "HMPS", 7L, "Rapat", m, s));
    }

    @Test
    void pelanggaranValidasiBisaDitangkapSebagaiSpacePassException() {
        assertThrows(SpacePassException.class, () -> periksa(new AdminProdi(9, "admin", "Admin", true),
                "INDIVIDU", null, "", SEKARANG.plusDays(1), SEKARANG.plusDays(1).plusHours(1)));
    }
}
