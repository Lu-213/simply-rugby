package gu2.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

public class JwtUtil {
    // 保持你原来的密钥不变（关键！）
    private static final String secretKey = "fkbidfbiknaqnoepskdblidbgfibajblksjbnkjlbsdklf";
    private static final long expirationTime = 1000L * 60 * 60 * 24 * 7;

    /**
     * 生成jwt（保持你原来的逻辑）
     */
    public static String createJWT(Map<String, Object> claims) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        long expMillis = System.currentTimeMillis() + expirationTime;
        Date exp = new Date(expMillis);

        return Jwts.builder()
                .claims(claims)
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    /**
     * 保留你拦截器调用的parseJWT方法（核心：和拦截器匹配）
     * 返回值：Jws<Claims>（和你拦截器里的接收类型一致）
     */
    public static Jws<Claims> parseJWT(String token) throws Exception {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
        // 修复新版JJWT的解析语法，同时返回Jws<Claims>（适配你的拦截器）
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }

    /**
     * 新增：简化验证token是否有效（可选）
     */
    public static boolean isTokenValid(String token) {
        try {
            parseJWT(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}