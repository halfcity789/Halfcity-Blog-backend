package com.halfcity.blog.utils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class AESUtil {
    private static final String ALGORITHM = "AES/GCM-SIV/NoPadding";
    private static final int KEY_LEN = 256;   // 256 bit
    private static final int IV_LEN = 12;   // 96 bit
    private static final int TAG_LEN = 128;  // bit

//    static {
//        Security.addProvider(new BouncyCastleProvider());
//    }

    private AESUtil() {}

    public static String generateKeyBase64() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(KEY_LEN, new SecureRandom()); // 256 位强度
        SecretKey key = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public static String generateIVBase64() {
        byte[] iv = new byte[IV_LEN];            // GCM 推荐 12 字节
        new SecureRandom().nextBytes(iv);
        return Base64.getEncoder().encodeToString(iv);
    }

//    /**
//     * 随机生成 256-bit key，Base64 字符串返回
//     */
//    public static String generateKey() {
//        byte[] key = new byte[KEY_LEN];
//        new SecureRandom().nextBytes(key);
//        return Base64.getEncoder().encodeToString(key);
//    }

//    /**
//     * 加密
//     * @param plaintext 明文 UTF-8
//     * @param base64Key generateKey() 产生的 key
//     * @return Base64( nonce + ciphertext + tag )
//     */
//    public static String encrypt(String plaintext, String base64Key) {
//        try {
//            byte[] key   = Base64.getDecoder().decode(base64Key);
//            byte[] nonce = new byte[NONCE_LEN];
//            new SecureRandom().nextBytes(nonce);
//
//            Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
//            SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
//            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new javax.crypto.spec.GCMParameterSpec(TAG_LEN, nonce));
//
//            byte[] cipherText = cipher.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));
//
//            // nonce || cipherText
//            byte[] cipherWithNonce = new byte[nonce.length + cipherText.length];
//            System.arraycopy(nonce, 0, cipherWithNonce, 0, nonce.length);
//            System.arraycopy(cipherText, 0, cipherWithNonce, nonce.length, cipherText.length);
//
//            return Base64Utils.encodeToString(cipherWithNonce);
//        } catch (Exception e) {
//            throw new RuntimeException("AES-GCM-SIV encrypt error", e);
//        }
//    }

    public static byte[] encrypt(byte[] plaintext, byte[] key, byte[] iv) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
            SecretKeySpec ks = new SecretKeySpec(key, "AES");
            GCMParameterSpec gp = new GCMParameterSpec(TAG_LEN, iv);
            cipher.init(Cipher.ENCRYPT_MODE, ks, gp);

            return cipher.doFinal(plaintext);
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM-SIV encrypt error", e);
        }
    }

    /**
     * 加密
     * @param plaintext 明文 UTF-8
     * @param base64Key 32字节Key
     * @param base64Iv 12字节iv
     * @return Base64( ciphertext )
     */
    public static String encrypt(String plaintext, String base64Key, String base64Iv) {
        byte[] cipherText = encrypt(
                plaintext.getBytes(StandardCharsets.UTF_8),
                Base64.getDecoder().decode(base64Key),
                Base64.getDecoder().decode(base64Iv));
        return Base64.getEncoder().encodeToString(cipherText);
    }

    public static byte[] decrypt(byte[] ciphertext, byte[] key, byte[] iv) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
            SecretKeySpec ks = new SecretKeySpec(key, "AES");
            GCMParameterSpec gp = new GCMParameterSpec(TAG_LEN, iv);
            cipher.init(Cipher.DECRYPT_MODE, ks, gp);

            return cipher.doFinal(ciphertext);
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM-SIV decrypt error", e);
        }
    }

    /**
     * 加密
     * @param base64Ciphertext base64明文
     * @param base64Key 32字节Key
     * @param base64Iv 12字节iv
     * @return Base64( ciphertext )
     */
    public static String decrypt(String base64Ciphertext, String base64Key, String base64Iv) {
        byte[] plainText = decrypt(
                Base64.getDecoder().decode(base64Ciphertext),
                Base64.getDecoder().decode(base64Key),
                Base64.getDecoder().decode(base64Iv));
        return new String(plainText, StandardCharsets.UTF_8);
    }

//    /**
//     * 解密
//     * @param base64CipherText encrypt() 返回的字符串
//     * @param base64Key        generateKey() 产生的 key
//     */
//    public static String decrypt(String base64CipherText, String base64Key) {
//        try {
//            byte[] key  = Base64.getDecoder().decode(base64Key);
//            byte[] data = Base64.getDecoder().decode(base64CipherText);
//
//            if (data.length < NONCE_LEN) {
//                throw new IllegalArgumentException("Invalid cipher text length");
//            }
//
//            byte[] nonce = new byte[NONCE_LEN];
//            System.arraycopy(data, 0, nonce, 0, NONCE_LEN);
//
//            byte[] cipherBytes = new byte[data.length - NONCE_LEN];
//            System.arraycopy(data, NONCE_LEN, cipherBytes, 0, cipherBytes.length);
//
//            Cipher cipher = Cipher.getInstance(ALGORITHM, "BC");
//            SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
//            cipher.init(Cipher.DECRYPT_MODE, keySpec, new javax.crypto.spec.GCMParameterSpec(TAG_LEN, nonce));
//
//            byte[] plain = cipher.doFinal(cipherBytes);
//            return new String(plain, java.nio.charset.StandardCharsets.UTF_8);
//        } catch (Exception e) {
//            throw new RuntimeException("AES-GCM-SIV decrypt error", e);
//        }
//    }
}
