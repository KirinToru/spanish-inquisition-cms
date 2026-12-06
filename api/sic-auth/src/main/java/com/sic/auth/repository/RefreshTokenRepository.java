package com.sic.auth.repository;

import com.sic.auth.domain.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.Optional;

/**
 * Spring Data repository managing stateful refresh token sessions in refresh_tokens.
 *
 * @brief Repository for RefreshToken session entities.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Finds a refresh token session by SHA-256 token hash with a pessimistic write lock for safe rotation.
     *
     * @brief Lock and retrieve RefreshToken by token hash.
     * @param token Base64URL SHA-256 hash of the opaque refresh token.
     * @return Optional matching RefreshToken entity.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByToken(String token);

    /**
     * Finds an active, non-revoked, non-expired session by ID with the owning User eagerly fetched.
     *
     * @brief Retrieve active session with User for JWT Bearer validation.
     * @param id RefreshToken primary key ID (JWT subject).
     * @param now Current UTC instant.
     * @return Optional active RefreshToken entity.
     */
    @EntityGraph(attributePaths = "user")
    Optional<RefreshToken> findByIdAndRevokedFalseAndExpiresAtAfter(Long id, Instant now);
}
