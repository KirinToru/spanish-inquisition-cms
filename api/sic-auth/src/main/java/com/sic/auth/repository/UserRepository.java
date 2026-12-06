package com.sic.auth.repository;

import com.sic.auth.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data repository for authenticated user accounts in the users table.
 *
 * @brief Repository for User entities.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a user account by its unique username.
     *
     * @brief Find User by username.
     * @param username Unique login name.
     * @return Optional matching User entity.
     */
    Optional<User> findByUsername(String username);
}
