package com.yuanhaoran.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
@Slf4j
@Component
public class JWTUtil {

    // 密钥
    private final Key secretKey;

    @Value("${jwt.expire-hours}")
    private int expireHours;
    
    /**
     * 构造方法，使用配置文件中的密钥
     */
    public JWTUtil(@Value("${jwt.secret}") String secret) {
        // 使用配置文件中的密钥生成Key对象
        // 确保密钥长度足够（至少32字节）
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        log.info("JWT密钥初始化成功");
    }

    /**
     * 生成token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 角色
     * @return token
     */
    public String generateToken(Long userId, String username, Integer role) {
        // 设置过期时间
        Date expireDate = new Date(System.currentTimeMillis() + expireHours * 60 * 60 * 1000);

        // 设置claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        // 生成token
        String token = Jwts.builder()
                .setClaims(claims)
                .setExpiration(expireDate)
                .setIssuedAt(new Date())
                .signWith(secretKey)
                .compact();

        return token;
    }

    /**
     * 解析token
     * @param token token
     * @return claims
     */
    public Claims parseToken(String token) {
        try {
            // 直接使用parserBuilder解析，它会自动处理URL-safe base64编码
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims;
        } catch (Exception e) {
            log.error("解析token失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 从token中获取用户ID
     * @param token token
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return Long.parseLong(claims.get("userId").toString());
        }
        return null;
    }

    /**
     * 从token中获取用户名
     * @param token token
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.get("username").toString();
        }
        return null;
    }

    /**
     * 从token中获取角色
     * @param token token
     * @return 角色
     */
    public Integer getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return Integer.parseInt(claims.get("role").toString());
        }
        return null;
    }

    /**
     * 验证token是否有效
     * @param token token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            // 直接使用parserBuilder解析，它会自动处理URL-safe base64编码
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.error("token无效：{}", e.getMessage());
            return false;
        }
    }

}