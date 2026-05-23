package com.wenjing.xiaoyun.auth.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT 工具类
 * 核心：生成Token、解析Token、验证Token
 * 依赖：io.jsonwebtoken (jjwt)
 */
@Component // 交给Spring管理，随处可用
public class JwtUtils {

    // 1. 秘钥（签名钥匙）：用来加密/解密Token，绝对不能泄露！
    private final String jwtSecret = "xiaoyunChatSecretKeyForJWTTokenGenerationAndValidation";

    // 2. Token过期时间：86400000 毫秒 = 24小时
    private final int jwtExpirationMs = 86400000;

    /**
     * 获取签名密钥（把字符串转成HS256算法需要的密钥对象）
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * 【核心】生成 JWT Token
     * @param userId   用户ID
     * @param username 用户名
     * @return 加密后的Token字符串
     */
    public String generateJwtToken(Long userId, String username) {
        return Jwts.builder()
                .setSubject(username)          // 主题：存用户名
                .claim("userId", userId)        // 自定义字段：存用户ID（关键！）
                .setIssuedAt(new Date())        // 签发时间：现在
                .setExpiration(new Date(
                        new Date().getTime() + jwtExpirationMs
                ))                              // 过期时间：现在 + 24小时
                .signWith(                      // 签名：用秘钥 + HS256算法加密
                        getSigningKey(),
                        SignatureAlgorithm.HS256
                )
                .compact();                     // 压缩成最终的Token字符串
    }

    /**
     * 从 Token 解析出 用户名
     */
    public String getUsernameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // 用秘钥解密
                .build()
                .parseClaimsJws(token)          // 解析Token
                .getBody()                      // 获取载荷（存数据的地方）
                .getSubject();                  // 取出用户名
    }

    /**
     * 从 Token 解析出 用户ID
     * 过滤器和获取用户ID方法全靠它！
     */
    public Long getUserIdFromJwtToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("userId", Long.class); // 取出自定义字段 userId
    }

    /**
     * 校验 Token 是否合法
     * @return true=合法有效，false=无效/过期/伪造
     */
    public boolean validateJwtToken(String authToken) {
        try {
            // 尝试解析：能解析成功就是没被篡改、没过期
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 解析失败：过期、签名错误、格式错误...
            //System.err.println("JWT token validation error: " + e.getMessage());
        }
        return false;
    }
}