package id.polmed.spacepass.controller;

import static org.junit.jupiter.api.Assertions.*;

import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.model.BarisLaporan;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

// Atribusi AI (Claude): kelas uji ini dibuat dengan bantuan AI untuk menguji pengurutan (Comparator),
// penyaringan (lambda), rekap (Map), dan pelepasan tanda kutip CSV pada LaporanController.
class LaporanControllerTest {
    private final LaporanController controller = new LaporanController(null);

    private static BarisLaporan baris(String kode, String status, LocalDateTime tanggal) {
        return new BarisLaporan(kode, "Pemohon " + kode, "Kegiatan", status, tanggal);
    }

    private final List<BarisLaporan> data = List.of(
            baris("PSP-B", "DISETUJUI", LocalDateTime.of(2026, 12, 1, 8, 0)),
            baris("PSP-A", "DIAJUKAN", LocalDateTime.of(2026, 12, 3, 8, 0)),
            baris("PSP-C", "DISETUJUI", null),
            baris("PSP-D", "DITOLAK", LocalDateTime.of(2026, 12, 3, 8, 0)));

    @Test
    void urutanTerbaruDuluBarisTanpaTanggalDiBawah() {
        List<String> kode = controller.urutkanTerbaru(data).stream().map(BarisLaporan::kode).toList();
        // tanggal sama (PSP-A, PSP-D) diurutkan menurut kode; yang tanpa tanggal paling bawah
        assertEquals(List.of("PSP-A", "PSP-D", "PSP-B", "PSP-C"), kode);
    }

    @Test
    void saringStatusTidakMembedakanHurufDanKosongBerartiSemua() {
        assertEquals(2, controller.saringStatus(data, "disetujui").size());
        assertEquals(4, controller.saringStatus(data, "").size());
        assertEquals(4, controller.saringStatus(data, null).size());
        assertTrue(controller.saringStatus(data, "SELESAI").isEmpty());
    }

    @Test
    void rekapPerStatusMenghitungDanTerurut() {
        Map<String, Long> rekap = controller.rekapPerStatus(data);
        assertEquals(2L, rekap.get("DISETUJUI"));
        assertEquals(1L, rekap.get("DIAJUKAN"));
        assertEquals(List.of("DIAJUKAN", "DISETUJUI", "DITOLAK"), List.copyOf(rekap.keySet()));
    }

    // Nilai batas: nilai CSV yang berisi tanda kutip, dan nilai null.
    @Test
    void csvMenggandakanKutipDanNullMenjadiKosong() {
        assertEquals("\"Rapat \"\"besar\"\"\"", LaporanController.csv("Rapat \"besar\""));
        assertEquals("\"\"", LaporanController.csv(null));
    }

    // Keadaan gagal: berkas tujuan belum dipilih.
    @Test
    void eksporTanpaBerkasTujuanDitolakDenganPesanJelas() {
        DataTidakValidException e = assertThrows(DataTidakValidException.class, () -> controller.eksporCsv(null));
        assertTrue(e.getMessage().contains("Pilih lokasi"));
    }
}
