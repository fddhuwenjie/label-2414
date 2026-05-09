package com.smartcommunity.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码工具类
 * Password Utility with Salted SHA-256 Encryption
 */
public class PasswordUtil {

    private static final int SALT_LENGTH = 16;
    private static final String SEPARATOR = ":";

    /**
     * 使用加盐SHA-256加密密码
     * @param password 原始密码
     * @return 格式为 "salt:hash" 的加密密码
     */
    public static String encrypt(String password) {
        byte[] salt = generateSalt();
        String hash = hashWithSalt(password, salt);
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        return saltBase64 + SEPARATOR + hash;
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码（格式为 "salt:hash"）
     * @return 是否匹配
     */
    public static boolean verify(String rawPassword, String encodedPassword) {
        // 兼容旧版无盐格式
        if (!encodedPassword.contains(SEPARATOR)) {
            String hash = hashWithoutSalt(rawPassword);
            return hash.equals(encodedPassword);
        }

        String[] parts = encodedPassword.split(SEPARATOR, 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        String expectedHash = parts[1];
        String actualHash = hashWithSalt(rawPassword, salt);
        return actualHash.equals(expectedHash);
    }

    /**
     * 生成随机盐值
     */
    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    /**
     * 使用盐值进行SHA-256哈希
     */
    private static String hashWithSalt(String password, byte[] salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    /**
     * 无盐SHA-256哈希（兼容旧数据）
     */
    private static String hashWithoutSalt(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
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
