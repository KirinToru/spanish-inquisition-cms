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
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests covering inquisitors, interrogation scheduling, room collision 409, scribe transcripts, and RBAC.
 *
 * @brief End-to-end integration tests for /api/v1/inquisitors and /api/v1/interrogations.
 */
class InterrogationFlowIntegrationTest extends AbstractIntegrationTest {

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
    private String inquisitorToken;
    private String scribeToken;

    @BeforeEach
    void setUp() throws Exception {
        cleanDatabase(jdbcTemplate);
        accountService.create("admin_user", "admin@sic.local", PASSWORD, Role.ROLE_ADMIN);
        accountService.create("inq_user", "inq@sic.local", PASSWORD, Role.ROLE_INQUISITOR);
        accountService.create("scribe_user", "scribe@sic.local", PASSWORD, Role.ROLE_SCRIBE);

        adminToken = loginAndGetToken(mockMvc, objectMapper, "admin_user", PASSWORD);
        inquisitorToken = loginAndGetToken(mockMvc, objectMapper, "inq_user", PASSWORD);
        scribeToken = loginAndGetToken(mockMvc, objectMapper, "scribe_user", PASSWORD);
    }

    @Test
    void shouldScheduleInterrogationDetectCollisionAllowScribeRecordsAndEnforceRbac() throws Exception {
        // Non-admin cannot create inquisitor -> 403 flat ApiError
        mockMvc.perform(post("/api/v1/inquisitors")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Tomas de Torquemada\",\"rank\":\"Grand Inquisitor\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        // Admin creates inquisitor, room, and heretic
        long inquisitorId = createAndGetId(
                "/api/v1/inquisitors",
                adminToken,
                "{\"fullName\":\"Tomas de Torquemada\",\"rank\":\"Grand Inquisitor\",\"title\":\"Prior\"}"
        );
        long roomId = createAndGetId(
                "/api/v1/rooms",
                adminToken,
                "{\"roomNumber\":\"CHAMBER-01\",\"dungeonLevel\":-2,\"capacity\":4,\"status\":\"AVAILABLE\"}"
        );
        long hereticId = createAndGetId(
                "/api/v1/heretics",
                inquisitorToken,
                "{\"firstName\":\"Pedro\",\"lastName\":\"Vargas\",\"age\":42,\"baptized\":true,"
                        + "\"heresyType\":\"Sorcery\"}"
        );

        // Schedule interrogation with initial transcript -> 201
        MvcResult createdInterrogation = mockMvc.perform(post("/api/v1/interrogations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "hereticId": %d,
                                  "inquisitorId": %d,
                                  "roomId": %d,
                                  "startTime": "2026-12-10T10:00:00Z",
                                  "endTime": "2026-12-10T12:00:00Z",
                                  "methods": "Theological questioning",
                                  "outcome": "Pending",
                                  "transcript": "Initial opening statement recorded."
                                }
                                """.formatted(hereticId, inquisitorId, roomId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.hereticName", is("Pedro Vargas")))
                .andExpect(jsonPath("$.inquisitorName", is("Tomas de Torquemada")))
                .andExpect(jsonPath("$.roomNumber", is("CHAMBER-01")))
                .andExpect(jsonPath("$.sessionNumber", is(1)))
                .andExpect(jsonPath("$.outcome", is("Pending")))
                .andExpect(jsonPath("$.latestTranscript", is("Initial opening statement recorded.")))
                .andReturn();

        long interrogationId = objectMapper.readTree(createdInterrogation.getResponse().getContentAsString())
                .get("id").asLong();

        // Overlapping booking in same room -> 409 Conflict
        mockMvc.perform(post("/api/v1/interrogations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "hereticId": %d,
                                  "inquisitorId": %d,
                                  "roomId": %d,
                                  "startTime": "2026-12-10T11:00:00Z",
                                  "endTime": "2026-12-10T13:00:00Z",
                                  "methods": "Follow-up"
                                }
                                """.formatted(hereticId, inquisitorId, roomId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));

        // Invalid time range (endTime < startTime) -> 400 Bad Request
        mockMvc.perform(post("/api/v1/interrogations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "hereticId": %d,
                                  "inquisitorId": %d,
                                  "roomId": %d,
                                  "startTime": "2026-12-10T15:00:00Z",
                                  "endTime": "2026-12-10T14:00:00Z"
                                }
                                """.formatted(hereticId, inquisitorId, roomId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // Scribe appends additional protocol record -> 201
        mockMvc.perform(post("/api/v1/interrogations/" + interrogationId + "/records")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"transcript\":\"Second protocol entry recorded by scribe.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.interrogationId", is((int) interrogationId)))
                .andExpect(jsonPath("$.scribeUserId", notNullValue()))
                .andExpect(jsonPath("$.transcript", is("Second protocol entry recorded by scribe.")));

        // Verify both records exist and GET /interrogations/{id} reflects latestTranscript
        mockMvc.perform(get("/api/v1/interrogations/" + interrogationId + "/records")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/interrogations/" + interrogationId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latestTranscript", is("Second protocol entry recorded by scribe.")));

        // RBAC DELETE checks: 401 without token, 403 for INQUISITOR and SCRIBE (all with flat ApiError), 204 for ADMIN
        mockMvc.perform(delete("/api/v1/interrogations/" + interrogationId))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")))
                .andExpect(jsonPath("$.path", is("/api/v1/interrogations/" + interrogationId)));

        mockMvc.perform(delete("/api/v1/interrogations/" + interrogationId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.path", is("/api/v1/interrogations/" + interrogationId)));

        mockMvc.perform(delete("/api/v1/interrogations/" + interrogationId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        mockMvc.perform(delete("/api/v1/interrogations/" + interrogationId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());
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
