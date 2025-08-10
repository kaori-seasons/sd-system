package com.sd.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Component
public class JwtUtil {
    
    private static final String SECRET_KEY = "sd_system_secret_key_2024";
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000; // 24小时
    
    // Token黑名单，存储已登出的token
    private static final Set<String> BLACKLISTED_TOKENS = new HashSet<>();
    
    public String generateToken(String username, Long userId, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);
        
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
    }
    
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }
    
    public Long extractUserId(String token) {
        return extractClaims(token).get("userId", Long.class);
    }
    
    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }
    
    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }
    
    private Claims extractClaims(String token) {
        return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
    }
    
    public boolean validateToken(String token) {
        try {
            // 检查token是否在黑名单中
            if (BLACKLISTED_TOKENS.contains(token)) {
                return false;
            }
            
            return !extractExpiration(token).before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
    
    // 将token加入黑名单
    public void blacklistToken(String token) {
        BLACKLISTED_TOKENS.add(token);
    }
    
    // 清理过期的黑名单token（可选，用于内存管理）
    public void cleanupExpiredBlacklistedTokens() {
        BLACKLISTED_TOKENS.removeIf(token -> {
            try {
                return extractExpiration(token).before(new Date());
            } catch (Exception e) {
                return true; // 如果解析失败，也移除
            }
        });
    }
} 