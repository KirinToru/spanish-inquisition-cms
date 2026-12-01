package com.sic.auth.security;

import com.sic.auth.domain.RefreshToken;
import com.sic.auth.repository.RefreshTokenRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

public class BearerTokenFilter extends OncePerRequestFilter {
    private static final String PREFIX = "Bearer ";

    private final AccessTokens accessTokens;
    private final RefreshTokenRepository sessions;

    public BearerTokenFilter(AccessTokens accessTokens, RefreshTokenRepository sessions) {
        this.accessTokens = accessTokens;
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.regionMatches(true, 0, PREFIX, 0, PREFIX.length())) {
            authenticate(header.substring(PREFIX.length()));
        }
        chain.doFilter(request, response);
    }

    private void authenticate(String token) {
        long sessionId;
        try {
            sessionId = accessTokens.sessionId(token);
        } catch (JwtException | IllegalArgumentException exception) {
            return;
        }

        sessions.findByIdAndRevokedFalseAndExpiresAtAfter(sessionId, Instant.now())
                .map(RefreshToken::getUser)
                .filter(user -> user.isEnabled() && user.isAccountNonLocked())
                .ifPresent(user -> {
                    var context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                            user, null, user.getAuthorities()));
                    SecurityContextHolder.setContext(context);
                });
    }
}
