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
}
