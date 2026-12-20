package kg.ecla.astra.security;

import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.nio.charset.StandardCharsets;

/** One in-memory key per signed-in session. */
public final class Vault implements AutoCloseable {
    private static final SecureRandom RANDOM = new SecureRandom();
    private byte[] key;

    public static String salt() { return encode(random(16)); }
    private static byte[] random(int size) {
        byte[] bytes = new byte[size];
        RANDOM.nextBytes(bytes);
        return bytes;
    }
    private static String encode(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
    private static byte[] decode(String s) { return Base64.getDecoder().decode(s); }

    private static byte[] derive(char[] password, String salt) throws GeneralSecurityException {
        var spec = new PBEKeySpec(password, decode(salt), 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally { spec.clearPassword(); }
    }
    public static String verifier(char[] password) throws GeneralSecurityException {
        String salt = salt();
        return salt + ":" + encode(derive(password, salt));
    }
    public static boolean matches(char[] password, String stored) throws GeneralSecurityException {
        String[] parts = stored.split(":");
        return MessageDigest.isEqual(decode(parts[1]), derive(password, parts[0]));
    }
    public Vault(char[] password, String keySalt) throws GeneralSecurityException {
        key = derive(password, keySalt);
    }
    private Cipher cipher(int mode, byte[] iv, String field) throws GeneralSecurityException {
        if (key == null) throw new IllegalStateException("Signed out");
        var c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(mode, new SecretKeySpec(key,"AES"), new GCMParameterSpec(128, iv));
        c.updateAAD(field.getBytes(StandardCharsets.UTF_8));
        return c;
    }
    public String seal(String value, String field) throws GeneralSecurityException {
        byte[] iv = random(12);
        return encode(iv) + ":" + encode(cipher(Cipher.ENCRYPT_MODE,iv,field)
                .doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }
    public String open(String value, String field) throws GeneralSecurityException {
        String[] parts = value.split(":");
        return new String(cipher(Cipher.DECRYPT_MODE,decode(parts[0]),field)
                .doFinal(decode(parts[1])), StandardCharsets.UTF_8);
    }
    public void close() {
        if (key != null) Arrays.fill(key,(byte)0);
        key = null;
    }
}
