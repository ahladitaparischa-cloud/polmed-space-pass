package id.polmed.spacepass.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;

public final class PasswordUtil {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {}

    // Atribusi AI: utilitas hash password dibuat dengan PBKDF2 agar password tidak disimpan sebagai teks biasa.
    /**
     * Membuat hash password untuk disimpan di basis data.
     *
     * <p>Hasilnya berformat {@code iterasi:salt:hash} (Base64). Salt acak 16 byte dibuat baru pada setiap
     * pemanggilan, sehingga password yang sama menghasilkan teks hash yang berbeda; jangan membandingkan
     * hash dengan {@code equals}, gunakan {@link #verify}. Panjang tepat 8 karakter masih diterima.
     *
     * @throws IllegalArgumentException bila password null atau kurang dari 8 karakter
     */
    public static String hash(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password minimal 8 karakter.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password.toCharArray(), salt, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * Mencocokkan password dengan hash tersimpan.
     *
     * <p>Tidak pernah melempar eksepsi: hash yang rusak, kosong, atau berformat salah dianggap tidak cocok
     * dan hasilnya {@code false}, agar data lama yang cacat tidak membuat aplikasi berhenti saat login.
     */
    public static boolean verify(String password, String encoded) {
        if (password == null || encoded == null) return false;
        try {
            String[] parts = encoded.split(":");
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(password.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Tidak dapat memproses password.", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
