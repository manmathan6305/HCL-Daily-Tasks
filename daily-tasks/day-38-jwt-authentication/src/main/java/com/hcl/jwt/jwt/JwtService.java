package com.hcl.jwt.jwt;

import com.hcl.jwt.auth.AppUserEntity;
import com.hcl.jwt.auth.RevokedTokenEntity;
import com.hcl.jwt.auth.RevokedTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    public static final String TYPE_ACCESS = "ACCESS";
    public static final String TYPE_REFRESH = "REFRESH";

    private final SecretKey signingKey;
    private final JwtProperties properties;
    private final RevokedTokenRepository revokedTokenRepository;

    public JwtService(JwtProperties properties, RevokedTokenRepository revokedTokenRepository) {
        byte[] keyBytes = Decoders.BASE64.decode(properties.secret());
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret must decode to at least 256 bits (32 bytes).");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.properties = properties;
        this.revokedTokenRepository = revokedTokenRepository;
    }

    public String generateAccessToken(AppUserEntity user) {
        return buildToken(user, TYPE_ACCESS, properties.accessExpirationMs());
    }

    public String generateRefreshToken(AppUserEntity user) {
        return buildToken(user, TYPE_REFRESH, properties.refreshExpirationMs());
    }

    public long getAccessExpirationSeconds() {
        return properties.accessExpirationMs() / 1000L;
    }

    public Claims parseAndValidate(String token, String expectedType) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String tokenType = claims.get("type", String.class);
        if (!expectedType.equals(tokenType)) {
            throw new JwtException("Unexpected token type: " + tokenType);
        }
        String jti = claims.getId();
        if (jti == null || revokedTokenRepository.existsById(jti)) {
            throw new JwtException("Token has been revoked.");
        }
        return claims;
    }

    public void revokeToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String jti = claims.getId();
            Instant exp = claims.getExpiration() != null ? claims.getExpiration().toInstant() : Instant.now();
            if (jti != null && !revokedTokenRepository.existsById(jti)) {
                revokedTokenRepository.save(new RevokedTokenEntity(jti, exp, Instant.now()));
            }
        } catch (JwtException ignored) {
            // Already expired or invalid signature
        }
    }

    private String buildToken(AppUserEntity user, String tokenType, long ttlMs) {
        Instant now = Instant.now();
        Instant exp = now.plusMillis(ttlMs);
        var builder = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getUsername())
                .claim("type", tokenType)
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey);
        if (user.getCustomerId() != null) {
            builder.claim("customerId", user.getCustomerId());
        }
        return builder.compact();
    }
}
