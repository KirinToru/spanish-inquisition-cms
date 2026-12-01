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

@Service
public class AuthService {
    private static final Base64.Encoder TOKEN_ENCODER = Base64.getUrlEncoder().withoutPadding();

    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository sessions;
    private final AccessTokens accessTokens;
    private final long refreshTtlSeconds;
    private final SecureRandom random = new SecureRandom();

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

    public record Tokens(String accessToken, String refreshToken, String tokenType, long expiresIn) {
    }
}
