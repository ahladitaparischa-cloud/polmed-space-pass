package id.polmed.spacepass.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test
    void hashDapatDiverifikasi() {
        String hash = PasswordUtil.hash("ContohPassword123");
        assertTrue(PasswordUtil.verify("ContohPassword123", hash));
        assertFalse(PasswordUtil.verify("password-salah", hash));
    }

    @Test
    void passwordTerlaluPendekDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordUtil.hash("123"));
    }

    // Nilai batas: tepat 8 karakter diterima, 7 karakter ditolak.
    // Atribusi AI (Claude): tiga tes di bawah ini ditambahkan dengan bantuan AI untuk memenuhi syarat
    // lima kasus uji dengan nilai batas dan keadaan gagal.
    @Test
    void panjangPasswordTepatDelapanDiterimaTujuhDitolak() {
        assertDoesNotThrow(() -> PasswordUtil.hash("12345678"));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash("1234567"));
    }

    @Test
    void passwordSamaMenghasilkanHashBerbedaKarenaSaltAcak() {
        String a = PasswordUtil.hash("PasswordSama1");
        String b = PasswordUtil.hash("PasswordSama1");
        assertNotEquals(a, b);
        assertTrue(PasswordUtil.verify("PasswordSama1", a));
        assertTrue(PasswordUtil.verify("PasswordSama1", b));
    }

    @Test
    void hashRusakDianggapTidakCocokTanpaMelemparEksepsi() {
        assertFalse(PasswordUtil.verify("apa-saja", "bukan-hash"));
        assertFalse(PasswordUtil.verify("apa-saja", null));
        assertFalse(PasswordUtil.verify(null, "1:abc:def"));
    }
}
