package id.polmed.spacepass.model;

import java.time.LocalDateTime;

/** Satu baris laporan peminjaman. {@code tanggal} bisa null bila data lama tidak mencatatnya. */
public record BarisLaporan(String kode, String pemohon, String kegiatan, String status,
                           LocalDateTime tanggal) {
}
