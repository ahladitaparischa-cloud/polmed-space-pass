package id.polmed.spacepass.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

// Atribusi AI (Claude): tes polimorfisme ini dibuat dengan bantuan AI.
class PenggunaTest {
    @Test
    void jenisPenggunaDitentukanOlehTurunanTanpaInstanceof() {
        List<Pengguna> semua = List.of(
                new AdminProdi(1, "admin", "Admin", true),
                new Mahasiswa(2, "2505181105", "Mhs", "TRPL", Role.MAHASISWA, true),
                new Mahasiswa(3, "2505181106", "Ketua", "TRPL", Role.PENGURUS_HMPS, true));
        List<String> jenis = semua.stream().map(Pengguna::getJenisPengguna).toList();
        assertEquals(List.of("Admin Prodi", "Mahasiswa", "Pengurus HMPS"), jenis);
    }
}
