package com.sic;

import com.sic.auth.domain.Role;
import com.sic.auth.repository.RefreshTokenRepository;
import com.sic.auth.repository.UserRepository;
import com.sic.auth.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end integration tests covering authentication lifecycle and RBAC enforcement.
 *
 * @brief Verifies login, /me, refresh token rotation, logout revocation, and admin user creation.
 */
class AuthFlowIntegrationTest extends AbstractIntegrationTest {

    private static final String ADMIN_PASSWORD = "AdminStrongPassword123!";
    private static final String INQUISITOR_PASSWORD = "InquisitorPassword123!";
    private static final String SCRIBE_PASSWORD = "ScribeStrongPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();

        accountService.create("grand_admin", "admin@sic.local", ADMIN_PASSWORD, Role.ROLE_ADMIN);
        accountService.create("torquemada", "inquisitor@sic.local", INQUISITOR_PASSWORD, Role.ROLE_INQUISITOR);
        accountService.create("scribe_mateo", "scribe@sic.local", SCRIBE_PASSWORD, Role.ROLE_SCRIBE);
    }

    @Test
    void shouldCompleteFullLoginMeRefreshAndLogoutLifecycle() throws Exception {
        // Step 1: Login and obtain initial access + refresh tokens
        JsonNode initialTokens = login("grand_admin", ADMIN_PASSWORD);
        String firstAccessToken = initialTokens.get("accessToken").asString();
        String firstRefreshToken = initialTokens.get("refreshToken").asString();

        assertThat(firstAccessToken).isNotBlank();
        assertThat(firstRefreshToken).isNotBlank();

        // Step 2: Verify /me returns authenticated account details
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("grand_admin")))
                .andExpect(jsonPath("$.email", is("admin@sic.local")))
                .andExpect(jsonPath("$.role", is("ROLE_ADMIN")));

        // Step 3: Rotate refresh token via /refresh
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + firstRefreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.refreshToken", notNullValue()))
                .andReturn();

        JsonNode rotatedTokens = objectMapper.readTree(refreshResult.getResponse().getContentAsString());
        String secondAccessToken = rotatedTokens.get("accessToken").asString();
        String secondRefreshToken = rotatedTokens.get("refreshToken").asString();

        assertThat(secondRefreshToken).isNotEqualTo(firstRefreshToken);

        // Old refresh token must be rejected after rotation
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + firstRefreshToken + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        // Old access token bound to revoked session must also be rejected
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstAccessToken))
                .andExpect(status().isUnauthorized());

        // New access token works on /me
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondAccessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("grand_admin")));

        // Step 4: Logout revokes the active session
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + secondRefreshToken + "\"}"))
                .andExpect(status().isNoContent());

        // Revoked access token and refresh token must fail after logout
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + secondAccessToken))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + secondRefreshToken + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldEnforceRoleBasedAccessControlOnCreateUserEndpoint() throws Exception {
        String newUserPayload = """
                {
                  "username": "new_scribe",
                  "email": "new.scribe@sic.local",
                  "password": "ValidPassword1234!",
                  "role": "ROLE_SCRIBE"
                }
                """;

        // Unauthenticated request -> 401
        mockMvc.perform(post("/api/v1/auth/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserPayload))
                .andExpect(status().isUnauthorized());

        // ROLE_INQUISITOR -> 403
        String inquisitorToken = login("torquemada", INQUISITOR_PASSWORD).get("accessToken").asString();
        mockMvc.perform(post("/api/v1/auth/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserPayload))
                .andExpect(status().isForbidden());

        // ROLE_SCRIBE -> 403
        String scribeToken = login("scribe_mateo", SCRIBE_PASSWORD).get("accessToken").asString();
        mockMvc.perform(post("/api/v1/auth/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserPayload))
                .andExpect(status().isForbidden());

        // ROLE_ADMIN -> 201 Created
        String adminToken = login("grand_admin", ADMIN_PASSWORD).get("accessToken").asString();
        mockMvc.perform(post("/api/v1/auth/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.username", is("new_scribe")))
                .andExpect(jsonPath("$.email", is("new.scribe@sic.local")))
                .andExpect(jsonPath("$.role", is("ROLE_SCRIBE")));
    }

    private JsonNode login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType", is("Bearer")))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
