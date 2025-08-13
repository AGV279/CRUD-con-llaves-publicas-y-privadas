package security;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class OpenSSLUtil {
    private static final String ALGORITHM = "DES";
    private static final String TRANSFORMATION = "DES/ECB/PKCS5Padding";
    private static final String DEFAULT_KEY = "mysecret"; // Clave de 8 caracteres (8 bytes)

    public static String encrypt(String value) throws Exception {
        return encrypt(DEFAULT_KEY, value);
    }

    public static String encrypt(String key, String value) throws Exception {
        if (value == null || value.isEmpty()) return value;
        
        byte[] keyBytes = adjustKey(key.getBytes("UTF-8"));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(value.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public static String decrypt(String encrypted) throws Exception {
        return decrypt(DEFAULT_KEY, encrypted);
    }

    public static String decrypt(String key, String encrypted) throws Exception {
        if (encrypted == null || encrypted.isEmpty()) return encrypted;
        
        byte[] keyBytes = adjustKey(key.getBytes("UTF-8"));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedBytes = Base64.getDecoder().decode(encrypted);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes, "UTF-8");
    }

    private static byte[] adjustKey(byte[] key) {
        byte[] adjustedKey = new byte[8];
        System.arraycopy(key, 0, adjustedKey, 0, Math.min(key.length, 8));
        return adjustedKey;
    }
}
