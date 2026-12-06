package com.sic.auth.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests verifying HS256 JWT generation, parsing, expiration, tampering, and key validation.
 *
 * @brief Unit tests for AccessTokens.
 */
class AccessTokensTest {

    private static final String VALID_SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    private static final String OTHER_SECRET =
            Base64.getEncoder().encodeToString("fedcba9876543210fedcba9876543210".getBytes());

    @Test
    void shouldIssueAndParseValidAccessToken() {
        AccessTokens accessTokens = new AccessTokens(VALID_SECRET, 900);
        Instant now = Instant.now();

        String token = accessTokens.issue(42L, now);

        assertThat(token).isNotBlank();
        assertThat(accessTokens.sessionId(token)).isEqualTo(42L);
        assertThat(accessTokens.ttlSeconds()).isEqualTo(900L);
    }

    @Test
    void shouldRejectExpiredAccessToken() {
        AccessTokens accessTokens = new AccessTokens(VALID_SECRET, 60);
        // Issue a token whose expiration is already in the past
        String expiredToken = accessTokens.issue(7L, Instant.now().minusSeconds(120));

        assertThatThrownBy(() -> accessTokens.sessionId(expiredToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectMalformedOrTamperedToken() {
        AccessTokens accessTokens = new AccessTokens(VALID_SECRET, 900);
        AccessTokens differentKeyTokens = new AccessTokens(OTHER_SECRET, 900);
        String foreignToken = differentKeyTokens.issue(99L, Instant.now());

        assertThatThrownBy(() -> accessTokens.sessionId("not-a-valid-jwt"))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> accessTokens.sessionId(foreignToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectShortOrInvalidSecretAndInvalidTtl() {
        String shortSecret = Base64.getEncoder().encodeToString("too-short-secret".getBytes());

        assertThatThrownBy(() -> new AccessTokens(shortSecret, 900))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 32 bytes");

        assertThatThrownBy(() -> new AccessTokens("!!!not-base64!!!", 900))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Base64");

        assertThatThrownBy(() -> new AccessTokens(VALID_SECRET, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive TTL");
    }
}
