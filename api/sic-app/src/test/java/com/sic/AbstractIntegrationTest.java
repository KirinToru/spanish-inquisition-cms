package com.sic;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base class for Spring Boot integration tests backed by a shared PostgreSQL 15 Testcontainer.
 *
 * @brief Shared integration test harness configuring Testcontainers PostgreSQL, cleanup, and JWT helpers.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    private static final String TEST_JWT_SECRET = "c2ljLWNpLXRlc3Qtand0LXNlY3JldC1rZXktMzJieXRlcyEh";

    private static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:15-alpine")
                    .withDatabaseName("spanish_inquisition")
                    .withUsername("postgres")
                    .withPassword("mysecretpassword");

    static {
        POSTGRES.start();
    }

    /**
     * Registers dynamic datasource and auth test properties for the shared container.
     *
     * @brief Bind Testcontainers JDBC coordinates and test JWT secret into Spring Environment.
     * @param registry Spring dynamic property registry.
     */
    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("sic.auth.jwt-secret", () -> TEST_JWT_SECRET);
    }

    /**
     * Truncates all application tables and resets identity sequences to ensure full isolation between tests.
     *
     * @brief Reset PostgreSQL schema data between integration test methods.
     * @param jdbcTemplate Spring JdbcTemplate bound to the Testcontainers datasource.
     */
    protected static void cleanDatabase(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute(
                "TRUNCATE TABLE interrogation_records, interrogations, heretic_sins, room_inventory, "
                        + "heretics, sins, inquisitors, interrogation_rooms, inventory_items, "
                        + "refresh_tokens, users RESTART IDENTITY CASCADE"
        );
    }

    /**
     * Performs a login request and returns the issued Bearer access token.
     *
     * @brief Authenticate a test account via POST /api/v1/auth/login.
     * @param mockMvc Configured MockMvc instance.
     * @param objectMapper Jackson ObjectMapper for parsing the JSON response.
     * @param username Account username.
     * @param password Account password.
     * @return Issued JWT access token string.
     * @throws Exception If the HTTP request fails.
     */
    protected static String loginAndGetToken(
            MockMvc mockMvc, ObjectMapper objectMapper, String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken")
                .asString();
    }
}
