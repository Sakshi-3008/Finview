package com.finview.platform.security;

import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class FinviewJwtService {

    private final SecretKey key;
    private final long expirationMs;

    public FinviewJwtService(
            @Value("${finview.jwt.secret}") String secret,
            @Value("${finview.jwt.expiration-ms:28800000}") long expirationMs) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("finview.jwt.secret must be at least 32 bytes (256 bits)");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(FinviewUserDocument user) {
        Date now = new Date();
        Date issuedAt = new Date(now.getTime() - 5000); // 5s clock skew buffer
        Date expiry = new Date(now.getTime() + expirationMs);
        var builder = Jwts.builder()
                .subject(user.getEmail())
                .claim("uid", user.getId())
                .claim("email", user.getEmail())
                .claim("name", user.getDisplayName())
                .claim("role", user.getRole() != null ? user.getRole().name() : FinviewRole.MANAGER.name())
                .claim("bankId", user.getBankId())
                .claim("bankName", user.getBankName())
                .issuedAt(issuedAt)
                .expiration(expiry)
                .signWith(key, Jwts.SIG.HS256);

        if (user.getLinkedCustomerId() != null && !user.getLinkedCustomerId().isBlank()) {
            builder.claim("cid", user.getLinkedCustomerId());
        }
        return builder.compact();
    }

    public FinviewPrincipal parseToken(String token) {
        Claims claims = Jwts.parser()
                .clockSkewSeconds(120) // 120s clock skew tolerance for rapid round-trips
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String roleStr = claims.get("role", String.class);
        FinviewRole role;
        if ("CREDIT_MANAGER".equalsIgnoreCase(roleStr)) {
            role = FinviewRole.FINANCIAL_ANALYST;
        } else if (roleStr != null && !roleStr.isBlank()) {
            role = FinviewRole.fromInput(roleStr);
        } else {
            role = FinviewRole.MANAGER;
        }

        return FinviewPrincipal.builder()
                .userId(claims.get("uid", String.class) != null ? claims.get("uid", String.class) : claims.getSubject())
                .email(claims.get("email", String.class) != null ? claims.get("email", String.class) : claims.getSubject())
                .displayName(claims.get("name", String.class) != null ? claims.get("name", String.class) : claims.getSubject())
                .role(role)
                .bankId(claims.get("bankId", String.class) != null ? claims.get("bankId", String.class) : BankContext.DEFAULT_BANK_ID)
                .bankName(claims.get("bankName", String.class))
                .linkedCustomerId(claims.get("cid", String.class))
                .build();
    }
}

