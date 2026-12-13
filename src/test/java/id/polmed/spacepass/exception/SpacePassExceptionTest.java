package id.polmed.spacepass.exception;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

// Atribusi AI (Claude): tes hierarki eksepsi ini dibuat dengan bantuan AI.
class SpacePassExceptionTest {
    @Test
    void semuaTurunanBisaDitangkapSebagaiInduk() {
        List<SpacePassException> semua = List.of(
                new DataTidakValidException("a"), new BentrokJadwalException("b"),
                new StatusPengajuanException("c"), new AksesDitolakException("d"));
        for (SpacePassException e : semua) {
            assertThrows(SpacePassException.class, () -> { throw e; });
        }
        assertEquals("b", semua.get(1).getMessage());
    }
}
