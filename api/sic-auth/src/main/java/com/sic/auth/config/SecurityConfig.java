package com.sic.auth.config;

import com.sic.auth.controller.AuthController;
import com.sic.auth.repository.RefreshTokenRepository;
import com.sic.auth.security.AccessTokens;
import com.sic.auth.security.BearerTokenFilter;
import com.sic.common.error.ApiError;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Spring Security configuration defining stateless JWT authentication, RBAC rules, and flat ApiError handlers.
 *
 * @brief Security filter chain and RBAC policy for Spanish Inquisition CMS REST API.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    private static final String[] DOMAIN_READ_PATHS = {
            "/api/v1/heretics/**",
            "/api/v1/sins/**",
            "/api/v1/inquisitors/**",
            "/api/v1/interrogations/**",
            "/api/v1/rooms/**",
            "/api/v1/inventory/**",
            "/api/v1/statistics/**"
    };

    private static final String[] OPERATIONAL_WRITE_PATHS = {
            "/api/v1/heretics/**",
            "/api/v1/sins/**",
            "/api/v1/interrogations/**",
            "/api/v1/rooms/**",
            "/api/v1/inventory/**"
    };

    /**
     * Provides BCrypt password hashing for user credentials.
     *
     * @brief Register BCryptPasswordEncoder bean.
     * @return PasswordEncoder instance.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures DAO-backed authentication manager.
     *
     * @brief Register AuthenticationManager using UserDetailsService and BCrypt.
     * @param users UserDetailsService implementation.
     * @param passwordEncoder PasswordEncoder bean.
     * @return AuthenticationManager instance.
     */
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder passwordEncoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    /**
     * Configures stateless JWT security, endpoint RBAC matrix, and flat ApiError responses for 401/403.
     *
     * @brief Build application SecurityFilterChain.
     * @param http HttpSecurity builder.
     * @param accessTokens JWT token parser/issuer.
     * @param sessions Refresh token repository validating active sessions.
     * @param objectMapper Jackson serializer used to emit flat ApiError JSON on 401/403.
     * @return Configured SecurityFilterChain.
     * @throws Exception If HTTP security configuration fails.
     */
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AccessTokens accessTokens,
            RefreshTokenRepository sessions,
            ObjectMapper objectMapper) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
                            writeApiError(
                                    response, objectMapper, HttpStatus.UNAUTHORIZED,
                                    "Authentication required", request);
                        })
                        .accessDeniedHandler((request, response, exception) -> writeApiError(
                                response, objectMapper, HttpStatus.FORBIDDEN,
                                "Access denied", request)))
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/ping",
                                "/v0/ping",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/ping", "/v0/ping").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                AuthController.PATH + "/login",
                                AuthController.PATH + "/refresh",
                                AuthController.PATH + "/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, AuthController.PATH + "/users").hasRole("ADMIN")
                        // Scribe protocol recording must be matched before general interrogation write rules
                        .requestMatchers(HttpMethod.POST, "/api/v1/interrogations/*/records")
                                .hasAnyRole("ADMIN", "INQUISITOR", "SCRIBE")
                        .requestMatchers(HttpMethod.GET, DOMAIN_READ_PATHS)
                                .hasAnyRole("ADMIN", "INQUISITOR", "SCRIBE")
                        .requestMatchers(HttpMethod.POST, "/api/v1/inquisitors/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/inquisitors/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/inquisitors/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, OPERATIONAL_WRITE_PATHS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, OPERATIONAL_WRITE_PATHS)
                                .hasAnyRole("ADMIN", "INQUISITOR")
                        .requestMatchers(HttpMethod.PUT, OPERATIONAL_WRITE_PATHS)
                                .hasAnyRole("ADMIN", "INQUISITOR")
                        .requestMatchers(HttpMethod.PATCH, OPERATIONAL_WRITE_PATHS)
                                .hasAnyRole("ADMIN", "INQUISITOR")
                        .anyRequest().authenticated())
                .addFilterBefore(
                        new BearerTokenFilter(accessTokens, sessions),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private static void writeApiError(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus status,
            String message,
            HttpServletRequest request) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiError payload = ApiError.of(status, message, request.getRequestURI());
        response.getWriter().write(objectMapper.writeValueAsString(payload));
    }
}
