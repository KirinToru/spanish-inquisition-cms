package com.sic.auth.domain;

import com.sic.common.security.AuthenticatedAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

/**
 * JPA entity mapped to the users table implementing Spring Security UserDetails and AuthenticatedAccount.
 *
 * @brief Persistent user account entity with BCrypt password hash and RBAC role.
 */
@Entity
@Table(name = "users")
public class User implements UserDetails, AuthenticatedAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "account_non_locked", nullable = false)
    private boolean accountNonLocked = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Default constructor required by JPA.
     *
     * @brief Create an empty User entity.
     */
    public User() {
    }

    /**
     * Creates a new user account with an encoded password and security role.
     *
     * @brief Construct a User entity.
     * @param username Unique login username.
     * @param email Unique email address.
     * @param password BCrypt-encoded password hash.
     * @param role Assigned RBAC Role.
     */
    public User(String username, String email, String password, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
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
     * Returns the Spring Security granted authority derived from the user's role.
     *
     * @brief Get granted authorities for RBAC evaluation.
     * @return Singleton collection containing the user's role authority.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    /**
     * Returns the encoded password hash.
     *
     * @brief Get BCrypt password hash.
     * @return Password hash string.
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Returns the unique username.
     *
     * @brief Get login username.
     * @return Username string.
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Indicates that accounts do not expire automatically.
     *
     * @brief Check whether the account is non-expired.
     * @return Always true.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indicates whether the account is unlocked.
     *
     * @brief Check whether the account is non-locked.
     * @return True if unlocked.
     */
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    /**
     * Indicates that credentials do not expire automatically.
     *
     * @brief Check whether credentials are non-expired.
     * @return Always true.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indicates whether the account is enabled.
     *
     * @brief Check whether the account is enabled.
     * @return True if enabled.
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Returns the primary key ID.
     *
     * @brief Get user ID.
     * @return Database ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the unique email address.
     *
     * @brief Get user email.
     * @return Email string.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Updates the email address.
     *
     * @brief Set user email.
     * @param email New email string.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Updates the login username.
     *
     * @brief Set username.
     * @param username New username string.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Updates the BCrypt password hash.
     *
     * @brief Set password hash.
     * @param password Encoded password hash.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the assigned RBAC role.
     *
     * @brief Get user role.
     * @return Role enum value.
     */
    public Role getRole() {
        return role;
    }

    /**
     * Updates the assigned RBAC role.
     *
     * @brief Set user role.
     * @param role New Role enum value.
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Updates the enabled status flag.
     *
     * @brief Set enabled flag.
     * @param enabled True to enable account.
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Updates the lock status flag.
     *
     * @brief Set accountNonLocked flag.
     * @param accountNonLocked True to unlock account.
     */
    public void setAccountNonLocked(boolean accountNonLocked) {
        this.accountNonLocked = accountNonLocked;
    }

    /**
     * Returns the account creation timestamp.
     *
     * @brief Get creation timestamp.
     * @return Creation Instant (UTC).
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
