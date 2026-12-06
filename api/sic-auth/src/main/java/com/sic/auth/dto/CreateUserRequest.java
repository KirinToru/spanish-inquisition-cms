package com.sic.auth.dto;

import com.sic.auth.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Validated request payload for creating a new authenticated user account.
 *
 * @brief Request DTO for POST /api/v1/auth/users and AdminBootstrap.
 */
public record CreateUserRequest(@NotBlank @Size(max = 50) String username,
                                @NotBlank @Email @Size(max = 100) String email,
                                @NotBlank @Size(min = 12, max = 72) String password,
                                @NotNull Role role) {
}
