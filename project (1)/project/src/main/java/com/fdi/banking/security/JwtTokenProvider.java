package com.fdi.banking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expirationMs;

    @Autowired
    public JwtTokenProvider(
            @Value("${jwt.secret:${JWT_SECRET:}}") String secret,
            @Value("${jwt.expiration-ms:28800000}") long expirationMs) {
        this(secret, expirationMs, true);
    }

    public JwtTokenProvider(String secret, long expirationMs, boolean checkEnv) {
        // Rule 4: Never hardcode the JWT signing secret. Read it from environment variable JWT_SECRET.
        String effectiveSecret = checkEnv ? System.getenv("JWT_SECRET") : null;
        if (effectiveSecret == null || effectiveSecret.isBlank()) {
            effectiveSecret = secret;
        }

        if (effectiveSecret == null || effectiveSecret.isBlank()) {
            throw new IllegalStateException(
                    "JWT_SECRET environment variable is missing. A cryptographically secure secret of at least 256 bits is required.");
        }

        byte[] secretBytes = effectiveSecret.getBytes(StandardCharsets.UTF_8);
        // Rule 5: Require a cryptographically secure secret of at least 256 bits (32 bytes).
        if (secretBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least 256 bits (32 bytes). Current length: " + secretBytes.length + " bytes.");
        }

        this.key = Keys.hmacShaKeyFor(secretBytes);
        this.expirationMs = expirationMs;
    }

    public String generateToken(String userId, String role, String customerId, String displayName) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        var builder = Jwts.builder()
                .subject(userId)
                .claim("role", role)
                .claim("name", displayName)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key, Jwts.SIG.HS256);

        if (customerId != null && !customerId.isBlank()) {
            builder.claim("cid", customerId);
        }

        return builder.compact();
    }

    public Claims parseAndValidateToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
