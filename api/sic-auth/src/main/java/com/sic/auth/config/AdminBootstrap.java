package com.sic.auth.config;

import com.sic.auth.domain.Role;
import com.sic.auth.dto.CreateUserRequest;
import com.sic.auth.repository.UserRepository;
import com.sic.auth.service.AccountService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Optional startup configuration that seeds an initial ROLE_ADMIN account when bootstrap is enabled.
 *
 * @brief Conditional admin user bootstrap triggered by sic.auth.bootstrap.enabled=true.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "sic.auth.bootstrap.enabled", havingValue = "true")
public class AdminBootstrap {

    /**
     * Registers an ApplicationRunner that idempotently creates the initial admin account.
     *
     * @brief Create startup runner seeding the bootstrap administrator.
     * @param accounts Service handling validated account creation.
     * @param users Repository used to verify whether the admin account already exists.
     * @param validator Bean validator for bootstrap credentials.
     * @param username Bootstrap admin username.
     * @param email Bootstrap admin email.
     * @param password Bootstrap admin password (12-72 UTF-8 bytes).
     * @return Configured ApplicationRunner bean.
     */
    @Bean
    ApplicationRunner bootstrapAdmin(
            AccountService accounts, UserRepository users, Validator validator,
            @Value("${sic.auth.bootstrap.username}") String username,
            @Value("${sic.auth.bootstrap.email}") String email,
            @Value("${sic.auth.bootstrap.password}") String password) {
        return arguments -> {
            var admin = new CreateUserRequest(username, email, password, Role.ROLE_ADMIN);
            if (!validator.validate(admin).isEmpty()) {
                throw new IllegalStateException("Invalid SIC_AUTH_BOOTSTRAP username, email or password");
            }
            if (adminExists(users, admin)) {
                return;
            }
            try {
                accounts.create(admin.username(), admin.email(), admin.password(), admin.role());
            } catch (ResponseStatusException exception) {
                if (!exception.getStatusCode().equals(HttpStatus.CONFLICT) || !adminExists(users, admin)) {
                    throw exception;
                }
            }
        };
    }

    private static boolean adminExists(UserRepository users, CreateUserRequest admin) {
        return users.findByUsername(admin.username()).map(user -> {
            if (user.getRole() != Role.ROLE_ADMIN || !user.getEmail().equals(admin.email())) {
                throw new IllegalStateException("Bootstrap username belongs to a different account");
            }
            return true;
        }).orElse(false);
    }
}
