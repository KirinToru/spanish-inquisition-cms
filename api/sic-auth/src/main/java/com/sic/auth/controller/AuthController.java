package com.sic.auth.controller;

import com.sic.auth.domain.Role;
import com.sic.auth.domain.User;
import com.sic.auth.dto.CreateUserRequest;
import com.sic.auth.service.AccountService;
import com.sic.auth.service.AuthService;
import com.sic.auth.service.AuthService.Tokens;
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

@RestController
@RequestMapping(AuthController.PATH)
public class AuthController {
    public static final String PATH = "/api/v1/auth";

    private final AuthService auth;
    private final AccountService accounts;

    public AuthController(AuthService auth, AccountService accounts) {
        this.auth = auth;
        this.accounts = accounts;
    }

    @PostMapping("/login")
    public ResponseEntity<Tokens> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(auth.login(request.username(), request.password()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Tokens> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        auth.logout(request.refreshToken());
    }

    @GetMapping("/me")
    public AccountResponse me(@AuthenticationPrincipal User user) {
        return AccountResponse.from(user);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = accounts.create(request.username(), request.email(), request.password(), request.role());
        return AccountResponse.from(user);
    }

    public record LoginRequest(@NotBlank @Size(max = 50) String username,
                               @NotBlank @Size(max = 72) String password) {
    }

    public record RefreshRequest(@NotNull @Pattern(regexp = "[A-Za-z0-9_-]{43}") String refreshToken) {
    }

    public record AccountResponse(Long id, String username, String email, Role role) {
        static AccountResponse from(User user) {
            return new AccountResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
        }
    }
}
