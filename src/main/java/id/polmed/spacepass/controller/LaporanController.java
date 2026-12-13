package id.polmed.spacepass.controller;

import id.polmed.spacepass.dao.LaporanDAO;
import id.polmed.spacepass.exception.DataTidakValidException;
import id.polmed.spacepass.model.BarisLaporan;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Penghubung antara tampilan laporan dan data: mengurutkan, menyaring, merekap, dan mengekspor.
 * Tampilan tidak boleh menulis SQL atau format CSV sendiri; semuanya lewat kelas ini.
 */
// Atribusi AI (Claude): kelas controller ini dibuat dengan bantuan AI untuk memisahkan logika laporan
// dari DashboardFrame (syarat MVC) dan untuk memakai Comparator, lambda, List, dan Map.
public class LaporanController {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LaporanDAO dao;

    public LaporanController() {
        this(new LaporanDAO());
    }

    public LaporanController(LaporanDAO dao) {
        this.dao = dao;
    }

    /**
     * Mengurutkan dari pengajuan terbaru. Baris tanpa tanggal ditaruh paling bawah, bukan
     * menyebabkan NullPointerException, karena data lama boleh tidak punya tanggal.
     * Bila tanggalnya sama, urutan mengikuti kode pengajuan agar hasilnya selalu sama.
     */
    public List<BarisLaporan> urutkanTerbaru(List<BarisLaporan> data) {
        Comparator<BarisLaporan> terbaruDulu = Comparator
                .comparing(BarisLaporan::tanggal, Comparator.nullsLast(Comparator.<java.time.LocalDateTime>reverseOrder()))
                .thenComparing(BarisLaporan::kode, Comparator.nullsLast(Comparator.<String>naturalOrder()));
        return data.stream().sorted(terbaruDulu).collect(Collectors.toList());
    }

    /** Menyaring berdasarkan status tanpa membedakan huruf besar/kecil; status kosong berarti semua baris. */
    public List<BarisLaporan> saringStatus(List<BarisLaporan> data, String status) {
        if (status == null || status.isBlank()) return List.copyOf(data);
        return data.stream().filter(b -> status.equalsIgnoreCase(b.status())).collect(Collectors.toList());
    }

    /** Menghitung jumlah pengajuan per status. Hasilnya terurut menurut nama status. */
    public Map<String, Long> rekapPerStatus(List<BarisLaporan> data) {
        return data.stream().collect(Collectors.groupingBy(
                b -> b.status() == null ? "TANPA STATUS" : b.status(), TreeMap::new, Collectors.counting()));
    }

    /**
     * Menulis laporan ke berkas CSV, pengajuan terbaru di atas.
     * Dipanggil dari SwingWorker, jadi pengulangan memeriksa tanda interupsi thread: bila jendela
     * ditutup (worker dibatalkan), penulisan berhenti dan berkas parsial tidak dibiarkan menggantung.
     *
     * @return jumlah baris data yang ditulis
     * @throws DataTidakValidException bila berkas tujuan kosong (belum dipilih)
     * @throws SQLException bila data gagal dibaca dari basis data
     * @throws IOException bila berkas tidak bisa ditulis
     */
    public int eksporCsv(File tujuan) throws SQLException, IOException {
        if (tujuan == null) throw new DataTidakValidException("Pilih lokasi berkas laporan terlebih dahulu.");
        List<BarisLaporan> data = urutkanTerbaru(dao.semua());
        int ditulis = 0;
        try (PrintWriter w = new PrintWriter(tujuan, "UTF-8")) {
            w.println("Kode,Pemohon,Kegiatan,Status,Tanggal");
            for (BarisLaporan b : data) {
                if (Thread.currentThread().isInterrupted()) break;
                w.println(csv(b.kode()) + "," + csv(b.pemohon()) + "," + csv(b.kegiatan()) + ","
                        + csv(b.status()) + "," + csv(b.tanggal() == null ? "" : b.tanggal().format(FORMAT_TANGGAL)));
                ditulis++;
            }
        }
        if (Thread.currentThread().isInterrupted()) tujuan.delete();
        return ditulis;
    }

    /** Membungkus nilai dengan tanda kutip dan menggandakan kutip di dalamnya, sesuai aturan CSV. */
    static String csv(String nilai) {
        return "\"" + (nilai == null ? "" : nilai.replace("\"", "\"\"")) + "\"";
    }
}
