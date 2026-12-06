package com.amsa.timetable.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private static final String ISSUER = "amsa-timetable-api";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String ACCESS_TYPE = "ACCESS";

    private final SecretKey key;
    private final long expirationMs;
    private final TokenRevocationService tokenRevocationService;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs,
            TokenRevocationService tokenRevocationService) {
        byte[] keyBytes = secret != null ? secret.getBytes(StandardCharsets.UTF_8) : new byte[0];
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes (256 bits).");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
        this.tokenRevocationService = tokenRevocationService;
    }

    public String generateToken(String username, String role, Long userId, String fullName) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);
        long tokenVersion = tokenRevocationService.getCurrentUserVersion(userId);

        return Jwts.builder()
                .issuer(ISSUER)
                .id(UUID.randomUUID().toString())
                .subject(username)
                .claim("role", role)
                .claim("userId", userId)
                .claim("fullName", fullName)
                .claim("ver", tokenVersion)
                .claim(CLAIM_TOKEN_TYPE, ACCESS_TYPE)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getUsernameFromJwt(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean validateToken(String authToken) {
        try {
            Claims claims = parseClaims(authToken);
            if (!ACCESS_TYPE.equals(claims.get(CLAIM_TOKEN_TYPE, String.class))) {
                return false;
            }
            Long userId = claims.get("userId", Long.class);
            Number verNum = claims.get("ver", Number.class);
            long tokenVersion = verNum != null ? verNum.longValue() : 0L;
            return !tokenRevocationService.isTokenRevoked(claims.getId(), userId, tokenVersion);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
