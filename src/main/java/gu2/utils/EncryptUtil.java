package gu2.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 加密工具类（恢复你原本的MD5加密逻辑）
 */
public class EncryptUtil {

    // 生成8位随机盐值
    public static String generateSalt() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    // MD5加密（密码+盐值）
    public static String md5Encrypt(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 密码+盐值拼接后加密
            md.update((password + salt).getBytes());
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b)); // 转16进制字符串
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
}