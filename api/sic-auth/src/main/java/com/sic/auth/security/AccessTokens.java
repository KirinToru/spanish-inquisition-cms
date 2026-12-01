package com.sic.auth.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Component
public class AccessTokens {
    private static final String ISSUER = "sic-api";

    private final SecretKey key;
    private final JwtParser parser;
    private final long ttlSeconds;

    public AccessTokens(@Value("${sic.auth.jwt-secret}") String secret,
                        @Value("${sic.auth.access-ttl-seconds}") long ttlSeconds) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("SIC_AUTH_JWT_SECRET must be Base64 encoded");
        }
        if (keyBytes.length < 32 || ttlSeconds <= 0) {
            throw new IllegalArgumentException("JWT requires a secret of at least 32 bytes and a positive TTL");
        }
        this.ttlSeconds = ttlSeconds;
        this.key = new SecretKeySpec(keyBytes, "HmacSHA256");
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(ISSUER)
                .build();
    }

    public String issue(long sessionId, Instant now) {
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(Long.toString(sessionId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public long sessionId(String token) {
        var jwt = parser.parseSignedClaims(token);
        if (!Jwts.SIG.HS256.getId().equals(jwt.getHeader().getAlgorithm())
                || jwt.getPayload().getExpiration() == null) {
            throw new JwtException("Invalid access token");
        }
        return Long.parseLong(jwt.getPayload().getSubject());
    }

    public long ttlSeconds() {
        return ttlSeconds;
    }
}
