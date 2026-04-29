package com.litelink.core.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 加密工具类
 * 提供基础的加密、解密、哈希功能
 */
public class CryptoUtil {

    private static final Logger logger = LogManager.getLogger(CryptoUtil.class);

    private static final String AES = "AES";
    private static final String AES_ECB_PKCS5 = "AES/ECB/PKCS5Padding";
    private static final String SHA_256 = "SHA-256";

    /**
     * 生成随机的 AES 密钥（128位）
     */
    public static SecretKey generateAesKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(AES);
            keyGen.init(128, new SecureRandom());
            return keyGen.generateKey();
        } catch (NoSuchAlgorithmException e) {
            logger.error("生成AES密钥失败: {}", e.getMessage());
            throw new RuntimeException("生成密钥失败", e);
        }
    }

    /**
     * 根据密码生成 AES 密钥
     */
    public static SecretKey generateKeyFromPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA_256);
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            // AES-128 需要 16 字节密钥
            byte[] keyBytes = new byte[16];
            System.arraycopy(hash, 0, keyBytes, 0, 16);
            return new SecretKeySpec(keyBytes, AES);
        } catch (NoSuchAlgorithmException e) {
            logger.error("从密码生成密钥失败: {}", e.getMessage());
            throw new RuntimeException("生成密钥失败", e);
        }
    }

    /**
     * 使用 AES 加密字节数据
     */
    public static byte[] encrypt(byte[] data, SecretKey key) {
        if (data == null || key == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(AES_ECB_PKCS5);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return cipher.doFinal(data);
        } catch (Exception e) {
            logger.error("加密失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 使用 AES 解密字节数据
     */
    public static byte[] decrypt(byte[] encryptedData, SecretKey key) {
        if (encryptedData == null || key == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(AES_ECB_PKCS5);
            cipher.init(Cipher.DECRYPT_MODE, key);
            return cipher.doFinal(encryptedData);
        } catch (Exception e) {
            logger.error("解密失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 使用 AES 加密字符串（返回 Base64 编码）
     */
    public static String encrypt(String plainText, SecretKey key) {
        if (plainText == null || key == null) {
            return null;
        }
        try {
            byte[] encrypted = encrypt(plainText.getBytes(StandardCharsets.UTF_8), key);
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            logger.error("加密字符串失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 使用 AES 解密 Base64 编码的字符串
     */
    public static String decrypt(String encryptedText, SecretKey key) {
        if (encryptedText == null || key == null) {
            return null;
        }
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decrypted = decrypt(encryptedBytes, key);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("解密字符串失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 使用密码加密字符串
     */
    public static String encryptWithPassword(String plainText, String password) {
        SecretKey key = generateKeyFromPassword(password);
        return encrypt(plainText, key);
    }

    /**
     * 使用密码解密字符串
     */
    public static String decryptWithPassword(String encryptedText, String password) {
        SecretKey key = generateKeyFromPassword(password);
        return decrypt(encryptedText, key);
    }

    /**
     * 使用密码加密字节数据
     */
    public static byte[] encryptWithPassword(byte[] data, String password) {
        SecretKey key = generateKeyFromPassword(password);
        return encrypt(data, key);
    }

    /**
     * 使用密码解密字节数据
     */
    public static byte[] decryptWithPassword(byte[] encryptedData, String password) {
        SecretKey key = generateKeyFromPassword(password);
        return decrypt(encryptedData, key);
    }

    /**
     * 将 SecretKey 转换为 Base64 字符串
     */
    public static String keyToString(SecretKey key) {
        if (key == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    /**
     * 从 Base64 字符串恢复 SecretKey
     */
    public static SecretKey stringToKey(String keyString) {
        if (keyString == null || keyString.isEmpty()) {
            return null;
        }
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyString);
            return new SecretKeySpec(keyBytes, AES);
        } catch (Exception e) {
            logger.error("从字符串恢复密钥失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 生成简单的校验码（用于验证数据完整性）
     */
    public static String generateChecksum(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(data);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            logger.error("生成校验码失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 字节数组转十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
