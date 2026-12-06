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

/**
 * Component responsible for signing and verifying HS256 JWT access tokens bound to session IDs.
 *
 * @brief HS256 JWT issuer and parser requiring a Base64 secret of at least 32 decoded bytes.
 */
@Component
public class AccessTokens {
    private static final String ISSUER = "sic-api";

    private final SecretKey key;
    private final JwtParser parser;
    private final long ttlSeconds;

    /**
     * Initializes the HMAC-SHA256 signing key and JWT parser after validating secret length and TTL.
     *
     * @brief Construct AccessTokens from Base64 secret and access token lifetime.
     * @param secret Base64-encoded secret decoding to at least 32 bytes.
     * @param ttlSeconds Positive token lifetime in seconds.
     */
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

    /**
     * Issues a signed HS256 JWT whose subject references a persistent RefreshToken session ID.
     *
     * @brief Issue a new JWT access token.
     * @param sessionId Persistent session primary key ID.
     * @param now Issuance UTC instant.
     * @return Compact JWT string.
     */
    public String issue(long sessionId, Instant now) {
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(Long.toString(sessionId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Validates a JWT signature, algorithm, issuer, and expiration, returning the embedded session ID.
     *
     * @brief Parse and verify a JWT access token.
     * @param token Compact JWT string.
     * @return Session ID extracted from the JWT subject claim.
     */
    public long sessionId(String token) {
        var jwt = parser.parseSignedClaims(token);
        if (!Jwts.SIG.HS256.getId().equals(jwt.getHeader().getAlgorithm())
                || jwt.getPayload().getExpiration() == null) {
            throw new JwtException("Invalid access token");
        }
        return Long.parseLong(jwt.getPayload().getSubject());
    }

    /**
     * Returns the configured access token lifetime in seconds.
     *
     * @brief Get access token TTL in seconds.
     * @return Positive TTL in seconds.
     */
    public long ttlSeconds() {
        return ttlSeconds;
    }
}
