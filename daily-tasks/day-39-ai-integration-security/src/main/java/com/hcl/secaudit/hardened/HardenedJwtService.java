package com.hcl.secaudit.hardened;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class HardenedJwtService {

    public static final String TYPE_ACCESS = "ACCESS";
    public static final String TYPE_REFRESH = "REFRESH";

    private final SecretKey signingKey;
    private final long accessExpirationMs;

    public HardenedJwtService(
            @Value("${security.jwt.secret}") String base64Secret,
            @Value("${security.jwt.access-expiration-ms:300000}") long accessExpirationMs) {
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must decode to at least 256 bits.");
        }
        if (accessExpirationMs <= 0 || accessExpirationMs > 900_000) {
            throw new IllegalStateException("Access token TTL must be between 1 ms and 15 minutes.");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpirationMs = accessExpirationMs;
    }

    public String issueAccessToken(String username, String role, String customerId) {
        return buildToken(username, role, customerId, TYPE_ACCESS, accessExpirationMs);
    }

    public String issueRefreshToken(String username, String role, String customerId) {
        return buildToken(username, role, customerId, TYPE_REFRESH, 604_800_000L);
    }

    public Claims parseAndValidateAccessToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (claims.getExpiration() == null) {
            throw new JwtException("Token missing required expiration.");
        }
        if (!TYPE_ACCESS.equals(claims.get("type", String.class))) {
            throw new JwtException("Non-access token rejected on API endpoint.");
        }
        return claims;
    }

    private String buildToken(String username, String role, String customerId, String type, long ttlMs) {
        Instant now = Instant.now();
        var builder = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(username)
                .claim("type", type)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(ttlMs)))
                .signWith(signingKey);
        if (customerId != null) {
            builder.claim("customerId", customerId);
        }
        return builder.compact();
    }
}
