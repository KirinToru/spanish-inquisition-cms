package com.sic.auth.service;

import com.sic.auth.domain.Role;
import com.sic.auth.domain.User;
import com.sic.auth.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

/**
 * Service implementing Spring Security UserDetailsService and validated user account provisioning.
 *
 * @brief Account lookup and creation service with BCrypt byte-length protection.
 */
@Service
public class AccountService implements UserDetailsService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructs the account service.
     *
     * @brief Inject UserRepository and PasswordEncoder.
     * @param users Repository for User accounts.
     * @param passwordEncoder BCrypt password encoder.
     */
    public AccountService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Loads a user account by username for Spring Security authentication.
     *
     * @brief Retrieve UserDetails by username.
     * @param username Login username.
     * @return Matching User entity.
     */
    @Override
    public User loadUserByUsername(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }

    /**
     * Creates a new user account after validating the 72-byte BCrypt input limit and uniqueness.
     *
     * @brief Provision a new user account with encoded password.
     * @param username Unique username.
     * @param email Unique email address.
     * @param password Plaintext password (<= 72 UTF-8 bytes).
     * @param role Assigned RBAC Role.
     * @return Persisted User entity.
     */
    @Transactional
    public User create(String username, String email, String password, Role role) {
        if (exceedsBCryptLimit(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
        }
        try {
            return users.saveAndFlush(new User(username, email, passwordEncoder.encode(password), role));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email is already in use");
        }
    }

    static boolean exceedsBCryptLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
