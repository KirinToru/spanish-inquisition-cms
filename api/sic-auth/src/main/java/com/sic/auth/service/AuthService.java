package com.sic.auth.service;

import com.sic.auth.domain.RefreshToken;
import com.sic.auth.domain.User;
import com.sic.auth.repository.RefreshTokenRepository;
import com.sic.auth.security.AccessTokens;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/**
 * Service implementing login, rotating refresh tokens, and session logout revocation.
 *
 * @brief Authentication and session lifecycle service.
 */
@Service
public class AuthService {
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository sessions;
    private final AccessTokens accessTokens;
    private final long refreshTtlSeconds;
    private final SecureRandom random = new SecureRandom();

    /**
     * Constructs the authentication service and ensures refresh TTL is not shorter than access TTL.
     *
     * @brief Inject authentication dependencies and refresh token lifetime.
     * @param authenticationManager Spring Security authentication manager.
     * @param sessions Repository persisting refresh token sessions.
     * @param accessTokens HS256 JWT issuer.
     * @param refreshTtlSeconds Refresh session TTL in seconds.
     */
    public AuthService(AuthenticationManager authenticationManager, RefreshTokenRepository sessions,
                       AccessTokens accessTokens, @Value("${sic.auth.refresh-ttl-seconds}") long refreshTtlSeconds) {
        if (refreshTtlSeconds < accessTokens.ttlSeconds()) {
            throw new IllegalArgumentException("Refresh token TTL must be at least as long as access token TTL");
        }
        this.authenticationManager = authenticationManager;
        this.sessions = sessions;
        this.accessTokens = accessTokens;
        this.refreshTtlSeconds = refreshTtlSeconds;
    }

    /**
     * Authenticates username/password credentials and issues a new access and refresh token pair.
     *
     * @brief Authenticate user credentials and create a session.
     * @param username Login username.
     * @param password Plaintext password.
     * @return Tokens record containing JWT accessToken and opaque refreshToken.
     */
    @Transactional
    public Tokens login(String username, String password) {
        if (AccountService.exceedsBCryptLimit(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        User user;
        try {
            var credentials = UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            user = (User) authenticationManager.authenticate(credentials).getPrincipal();
        } catch (BadCredentialsException | AccountStatusException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return issueTokens(user, Instant.now());
    }

    /**
     * Rotates an active refresh token by revoking the presented session and issuing a fresh pair.
     *
     * @brief Rotate refresh token and issue a new JWT access token.
     * @param token Opaque Base64URL refresh token string.
     * @return Fresh Tokens pair.
     */
    @Transactional
    public Tokens refresh(String token) {
        RefreshToken session = sessions.findByToken(hash(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        Instant now = Instant.now();
        User user = session.getUser();
        if (session.isRevoked() || !session.getExpiresAt().isAfter(now)
                || !user.isEnabled() || !user.isAccountNonLocked()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        session.setRevoked(true);
        return issueTokens(user, now);
    }

    /**
     * Revokes the session matching the provided refresh token if present.
     *
     * @brief Logout by revoking the refresh token session.
     * @param token Opaque refresh token string.
     */
    @Transactional
    public void logout(String token) {
        sessions.findByToken(hash(token)).ifPresent(session -> session.setRevoked(true));
    }

    private Tokens issueTokens(User user, Instant now) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refreshToken = TOKEN_ENCODER.encodeToString(bytes);
        RefreshToken session = sessions.save(new RefreshToken(
                user, hash(refreshToken), now.plusSeconds(refreshTtlSeconds), null));
        return new Tokens(accessTokens.issue(session.getId(), now), refreshToken, "Bearer", accessTokens.ttlSeconds());
    }

    private static String hash(String token) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return TOKEN_ENCODER.encodeToString(digest.digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    /**
     * Flat token response returned on successful login and token refresh.
     *
     * @brief Access and refresh token pair DTO.
     */
    public record Tokens(String accessToken, String refreshToken, String tokenType, long expiresIn) {
    }
}
