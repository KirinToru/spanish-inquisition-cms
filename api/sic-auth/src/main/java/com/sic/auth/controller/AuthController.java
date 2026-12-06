package com.sic.auth.controller;

import com.sic.auth.domain.Role;
import com.sic.auth.domain.User;
import com.sic.auth.dto.CreateUserRequest;
import com.sic.auth.service.AccountService;
import com.sic.auth.service.AuthService;
import com.sic.auth.service.AuthService.Tokens;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing authentication, session management, and admin user creation endpoints.
 *
 * @brief Endpoints under /api/v1/auth.
 */
@RestController
@RequestMapping(AuthController.PATH)
@Tag(name = "Authentication", description = "JWT login, session rotation, logout, and admin account creation")
public class AuthController {

    /** Base path for authentication endpoints. */
    public static final String PATH = "/api/v1/auth";

    private final AuthService auth;
    private final AccountService accounts;

    /**
     * Constructs the authentication controller.
     *
     * @brief Inject AuthService and AccountService.
     * @param auth Session authentication service.
     * @param accounts User account management service.
     */
    public AuthController(AuthService auth, AccountService accounts) {
        this.auth = auth;
        this.accounts = accounts;
    }

    /**
     * Authenticates credentials and returns an access + refresh token pair with Cache-Control: no-store.
     *
     * @brief Handle POST /api/v1/auth/login.
     * @param request Validated login credentials.
     * @return ResponseEntity containing Tokens DTO.
     */
    @Operation(summary = "Authenticate and issue JWT + refresh token")
    @PostMapping("/login")
    public ResponseEntity<Tokens> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(auth.login(request.username(), request.password()));
    }

    /**
     * Rotates a valid refresh token and issues a new access + refresh token pair.
     *
     * @brief Handle POST /api/v1/auth/refresh.
     * @param request Validated refresh token payload.
     * @return ResponseEntity containing rotated Tokens DTO.
     */
    @Operation(summary = "Rotate refresh token and issue new JWT")
    @PostMapping("/refresh")
    public ResponseEntity<Tokens> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.refresh(request.refreshToken()));
    }

    /**
     * Revokes the session bound to the supplied refresh token.
     *
     * @brief Handle POST /api/v1/auth/logout.
     * @param request Validated refresh token payload.
     */
    @Operation(summary = "Revoke refresh token session")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        auth.logout(request.refreshToken());
    }

    /**
     * Returns profile information for the currently authenticated principal.
     *
     * @brief Handle GET /api/v1/auth/me.
     * @param user Authenticated User principal.
     * @return Flat AccountResponse DTO.
     */
    @Operation(summary = "Get current authenticated account profile")
    @GetMapping("/me")
    public AccountResponse me(@AuthenticationPrincipal User user) {
        return AccountResponse.from(user);
    }

    /**
     * Creates a new user account (restricted to ROLE_ADMIN).
     *
     * @brief Handle POST /api/v1/auth/users.
     * @param request Validated user creation payload.
     * @return Created flat AccountResponse DTO.
     */
    @Operation(summary = "Create a new user account (ADMIN only)")
    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = accounts.create(request.username(), request.email(), request.password(), request.role());
        return AccountResponse.from(user);
    }

    /**
     * Request payload for credential login.
     *
     * @brief Login request DTO.
     */
    public record LoginRequest(@NotBlank @Size(max = 50) String username,
                               @NotBlank @Size(max = 72) String password) {
    }

    /**
     * Request payload carrying an opaque 43-character Base64URL refresh token.
     *
     * @brief Refresh/logout request DTO.
     */
    public record RefreshRequest(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{43}") String refreshToken) {
    }

    /**
     * Flat response DTO exposing public user account details.
     *
     * @brief Account profile response DTO.
     */
    public record AccountResponse(Long id, String username, String email, Role role) {
        static AccountResponse from(User user) {
            return new AccountResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
        }
    }
}
