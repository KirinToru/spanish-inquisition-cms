package com.sic.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * JPA entity mapped to refresh_tokens representing an active or revoked login session.
 *
 * @brief Persistent session entity storing SHA-256 hashed refresh tokens.
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true, length = 512)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "device_info")
    private String deviceInfo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty RefreshToken entity.
     */
    public RefreshToken() {
    }

    /**
     * Creates a new refresh token session entry.
     *
     * @brief Construct a RefreshToken entity.
     * @param user Owning User entity.
     * @param token SHA-256 hash of the issued opaque refresh token.
     * @param expiresAt Session expiration timestamp (UTC).
     * @param deviceInfo Optional client device metadata.
     */
    public RefreshToken(User user, String token, Instant expiresAt, String deviceInfo) {
        this.user = user;
        this.token = token;
        this.expiresAt = expiresAt;
        this.deviceInfo = deviceInfo;
    }

    /**
     * Populates the creation timestamp prior to persisting.
     *
     * @brief Set createdAt to current UTC instant.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    /**
     * Evaluates whether the session has passed its expiration timestamp.
     *
     * @brief Check if the refresh token is expired.
     * @return True if current time is after expiresAt.
     */
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    /**
     * Returns the session primary key ID (used as JWT subject).
     *
     * @brief Get session ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the owning user account.
     *
     * @brief Get owning User entity.
     * @return User entity.
     */
    public User getUser() {
        return user;
    }

    /**
     * Updates the owning user account.
     *
     * @brief Set owning User entity.
     * @param user User entity.
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Returns the hashed refresh token string.
     *
     * @brief Get stored token hash.
     * @return SHA-256 token hash.
     */
    public String getToken() {
        return token;
    }

    /**
     * Updates the hashed refresh token string.
     *
     * @brief Set stored token hash.
     * @param token SHA-256 token hash.
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Returns the expiration timestamp.
     *
     * @brief Get expiration instant.
     * @return Expiration Instant (UTC).
     */
    public Instant getExpiresAt() {
        return expiresAt;
    }

    /**
     * Updates the expiration timestamp.
     *
     * @brief Set expiration instant.
     * @param expiresAt Expiration Instant (UTC).
     */
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * Indicates whether the session has been revoked by logout or rotation.
     *
     * @brief Check if session is revoked.
     * @return True if revoked.
     */
    public boolean isRevoked() {
        return revoked;
    }

    /**
     * Updates the revocation flag.
     *
     * @brief Set revoked flag.
     * @param revoked True to revoke the session.
     */
    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    /**
     * Returns optional device metadata.
     *
     * @brief Get device info.
     * @return Device info string or null.
     */
    public String getDeviceInfo() {
        return deviceInfo;
    }

    /**
     * Updates optional device metadata.
     *
     * @brief Set device info.
     * @param deviceInfo Device metadata string.
     */
    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    /**
     * Returns the session creation timestamp.
     *
     * @brief Get creation timestamp.
     * @return Creation Instant (UTC).
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
