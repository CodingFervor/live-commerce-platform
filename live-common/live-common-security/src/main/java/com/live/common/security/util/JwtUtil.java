package com.live.common.security.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${live.jwt.secret:LiveCommercePlatformSecretKey2026ForJwtTokenSigning}")
    private String secret;

    @Value("${live.jwt.access-token-expire:7200000}")
    private long accessTokenExpire;

    @Value("${live.jwt.refresh-token-expire:604800000}")
    private long refreshTokenExpire;

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(Long userId, Map<String, Object> claims) {
        return buildToken(userId, claims, accessTokenExpire);
    }

    public String generateRefreshToken(Long userId) {
        return buildToken(userId, null, refreshTokenExpire);
    }

    private String buildToken(Long userId, Map<String, Object> claims, long expireMs) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expireMs);

        var builder = Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(expireDate);

        if (claims != null) {
            builder.claims(claims);
        }

        return builder.signWith(getSigningKey()).compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
