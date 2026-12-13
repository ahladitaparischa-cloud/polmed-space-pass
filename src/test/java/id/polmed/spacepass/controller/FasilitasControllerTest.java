package id.polmed.spacepass.controller;

import static org.junit.jupiter.api.Assertions.*;

import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.exception.SpacePassException;
import id.polmed.spacepass.model.DapatDinonaktifkan;
import id.polmed.spacepass.model.Fasilitas;
import id.polmed.spacepass.model.KategoriFasilitas;
import id.polmed.spacepass.model.Mahasiswa;
import id.polmed.spacepass.model.Role;
import java.util.List;
import org.junit.jupiter.api.Test;

// Atribusi AI (Claude): kelas uji ini dibuat dengan bantuan AI untuk menguji validasi fasilitas
// (nilai batas jumlah unit dan kapasitas) dan penghitungan data aktif lewat interface.
class FasilitasControllerTest {
    private static final KategoriFasilitas KATEGORI = new KategoriFasilitas(1, "Laboratorium Komputer", "RUANG");

    private Fasilitas fasilitas(String kode, int jumlah, Integer kapasitas, boolean aktif) {
        return new Fasilitas(1, kode, "Lab 1", "RUANG", KATEGORI, "Gedung N", jumlah, kapasitas, "BAIK", aktif);
    }

    @Test
    void jumlahUnitTepatSatuDiterimaNolDitolak() {
        assertDoesNotThrow(() -> FasilitasController.validasi(fasilitas("LAB-1", 1, null, true)));
        DataTidakValidException e = assertThrows(DataTidakValidException.class,
                () -> FasilitasController.validasi(fasilitas("LAB-1", 0, null, true)));
        assertEquals("Jumlah unit minimal 1.", e.getMessage());
    }

    @Test
    void kapasitasKosongDiterimaTetapiNolDitolak() {
        assertDoesNotThrow(() -> FasilitasController.validasi(fasilitas("LAB-1", 1, null, true)));
        assertThrows(DataTidakValidException.class,
                () -> FasilitasController.validasi(fasilitas("LAB-1", 1, 0, true)));
    }

    @Test
    void kodeKosongDitolakDanBisaDitangkapSebagaiSpacePassException() {
        assertThrows(SpacePassException.class,
                () -> FasilitasController.validasi(fasilitas(" ", 1, 30, true)));
    }

    @Test
    void angkaBukanBilanganDitolakDenganPesanMenyebutKolom() {
        DataTidakValidException e = assertThrows(DataTidakValidException.class,
                () -> FasilitasController.angka("dua", "Jumlah unit"));
        assertEquals("Jumlah unit harus berupa angka bulat.", e.getMessage());
        assertEquals(12, FasilitasController.angka(" 12 ", "Jumlah unit"));
        assertNull(FasilitasController.angkaOpsional("  ", "Kapasitas"));
    }

    @Test
    void hitungAktifMemprosesCampuranPenggunaDanFasilitasLewatInterface() {
        List<DapatDinonaktifkan> campuran = List.of(
                new Mahasiswa(1, "2505181105", "A", "TRPL", Role.MAHASISWA, true),
                new Mahasiswa(2, "2505181106", "B", "TRPL", Role.MAHASISWA, false),
                fasilitas("LAB-1", 1, 30, true),
                fasilitas("LAB-2", 1, 30, false));
        assertEquals(2, FasilitasController.hitungAktif(campuran));
    }
}
