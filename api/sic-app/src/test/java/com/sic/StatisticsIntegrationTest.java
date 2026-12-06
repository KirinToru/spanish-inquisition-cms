package com.sic;

import com.sic.auth.domain.Role;
import com.sic.auth.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests verifying database-side verdict, baptism, interrogation, and heresy type statistics.
 *
 * @brief End-to-end integration tests for GET /api/v1/statistics/verdicts.
 */
class StatisticsIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD = "StrongTestPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountService accountService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;
    private String scribeToken;

    @BeforeEach
    void setUp() throws Exception {
        cleanDatabase(jdbcTemplate);
        accountService.create("admin_user", "admin@sic.local", PASSWORD, Role.ROLE_ADMIN);
        accountService.create("scribe_user", "scribe@sic.local", PASSWORD, Role.ROLE_SCRIBE);

        adminToken = loginAndGetToken(mockMvc, objectMapper, "admin_user", PASSWORD);
        scribeToken = loginAndGetToken(mockMvc, objectMapper, "scribe_user", PASSWORD);
    }

    @Test
    void shouldComputeAccurateDatabaseAggregationsForVerdictsAndHeresies() throws Exception {
        // Unauthenticated request -> 401 flat ApiError
        mockMvc.perform(get("/api/v1/statistics/verdicts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.path", is("/api/v1/statistics/verdicts")));

        long h1 = createAndGetId("/api/v1/heretics", adminToken, """
                {"firstName":"A","lastName":"One","age":30,"baptized":true,
                 "verdict":"Stake","heresyType":"Alchemy"}
                """);
        long h2 = createAndGetId("/api/v1/heretics", adminToken, """
                {"firstName":"B","lastName":"Two","age":40,"baptized":true,
                 "verdict":"Stake","heresyType":"Alchemy"}
                """);
        createAndGetId("/api/v1/heretics", adminToken, """
                {"firstName":"C","lastName":"Three","age":25,"baptized":false,
                 "verdict":"Penance","heresyType":"Blasphemy"}
                """);
        createAndGetId("/api/v1/heretics", adminToken, """
                {"firstName":"D","lastName":"Four","age":50,"baptized":false,"heresyType":"Sorcery"}
                """);

        long inquisitorId = createAndGetId("/api/v1/inquisitors", adminToken,
                "{\"fullName\":\"Inquisitor Ximenez\",\"rank\":\"Cardinal\"}");
        long roomId = createAndGetId("/api/v1/rooms", adminToken,
                "{\"roomNumber\":\"STAT-01\",\"dungeonLevel\":-1,\"capacity\":3}");

        createAndGetId("/api/v1/interrogations", adminToken, """
                {"hereticId":%d,"inquisitorId":%d,"roomId":%d,
                 "startTime":"2026-12-11T09:00:00Z","endTime":"2026-12-11T10:00:00Z"}
                """.formatted(h1, inquisitorId, roomId));
        createAndGetId("/api/v1/interrogations", adminToken, """
                {"hereticId":%d,"inquisitorId":%d,"roomId":%d,
                 "startTime":"2026-12-11T10:00:00Z","endTime":"2026-12-11T11:00:00Z"}
                """.formatted(h2, inquisitorId, roomId));

        mockMvc.perform(get("/api/v1/statistics/verdicts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHeretics", is(4)))
                .andExpect(jsonPath("$.baptizedCount", is(2)))
                .andExpect(jsonPath("$.unbaptizedCount", is(2)))
                .andExpect(jsonPath("$.totalInterrogations", is(2)))
                .andExpect(jsonPath("$.verdictCounts", hasSize(3)))
                .andExpect(jsonPath("$.verdictCounts[0].verdict", is("Stake")))
                .andExpect(jsonPath("$.verdictCounts[0].count", is(2)))
                .andExpect(jsonPath("$.heresyTypeCounts", hasSize(3)))
                .andExpect(jsonPath("$.heresyTypeCounts[0].heresyType", is("Alchemy")))
                .andExpect(jsonPath("$.heresyTypeCounts[0].count", is(2)));
    }

    private long createAndGetId(String path, String token, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
