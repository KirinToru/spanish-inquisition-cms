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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests covering heretic registration, auto-linked sins, filtering, verdicts, and RBAC.
 *
 * @brief End-to-end integration tests for /api/v1/heretics and /api/v1/sins.
 */
class HereticFlowIntegrationTest extends AbstractIntegrationTest {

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
    void shouldRegisterHereticsAutoLinkSinsFilterAndManageVerdicts() throws Exception {
        // Register first heretic with heresyType -> auto-creates Sin entry
        MvcResult firstCreate = mockMvc.perform(post("/api/v1/heretics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Mateo",
                                  "lastName": "Alvarez",
                                  "age": 37,
                                  "baptized": true,
                                  "alias": "El Alquimista",
                                  "originPlace": "Toledo",
                                  "verdict": "Stake",
                                  "heresyType": "Alchemy"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.firstName", is("Mateo")))
                .andExpect(jsonPath("$.lastName", is("Alvarez")))
                .andExpect(jsonPath("$.age", is(37)))
                .andExpect(jsonPath("$.baptized", is(true)))
                .andExpect(jsonPath("$.heresyType", is("Alchemy")))
                .andExpect(jsonPath("$.verdict", is("Stake")))
                .andExpect(jsonPath("$.status", is("UNDER_INVESTIGATION")))
                .andExpect(jsonPath("$.registrationDate", notNullValue()))
                .andReturn();

        long firstId = objectMapper.readTree(firstCreate.getResponse().getContentAsString())
                .get("id").asLong();

        // Register second heretic reusing same heresyType case-insensitively + different verdict
        mockMvc.perform(post("/api/v1/heretics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Clara",
                                  "lastName": "Mendoza",
                                  "age": 24,
                                  "baptized": false,
                                  "verdict": "Penance",
                                  "heresyType": "alchemy"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.heresyType", is("Alchemy")));

        // Only one Sin row should exist for Alchemy
        mockMvc.perform(get("/api/v1/sins")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].heresyType", is("Alchemy")));

        // Duplicate sin creation via /api/v1/sins returns 409 Conflict
        mockMvc.perform(post("/api/v1/sins")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"heresyType\":\"ALCHEMY\",\"severityLevel\":\"CAPITAL\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        // Register third heretic with a different heresyType
        mockMvc.perform(post("/api/v1/heretics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Tomas",
                                  "lastName": "Ruiz",
                                  "age": 50,
                                  "baptized": true,
                                  "verdict": "Acquitted",
                                  "heresyType": "Blasphemy"
                                }
                                """))
                .andExpect(status().isCreated());

        // Full list returns 3 heretics
        mockMvc.perform(get("/api/v1/heretics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // Filter by heresyType
        mockMvc.perform(get("/api/v1/heretics")
                        .param("heresyType", "alch")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Filter by verdict
        mockMvc.perform(get("/api/v1/heretics")
                        .param("verdict", "penance")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Clara")));

        // Filter by baptized=false
        mockMvc.perform(get("/api/v1/heretics")
                        .param("baptized", "false")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Clara")));

        // Filter by search substring on lastName
        mockMvc.perform(get("/api/v1/heretics")
                        .param("search", "ruiz")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Tomas")));

        // Full update (PUT)
        mockMvc.perform(put("/api/v1/heretics/" + firstId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Mateo",
                                  "lastName": "Alvarez-Updated",
                                  "age": 38,
                                  "baptized": true,
                                  "status": "CONVICTED",
                                  "verdict": "Stake",
                                  "heresyType": "Witchcraft"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName", is("Alvarez-Updated")))
                .andExpect(jsonPath("$.heresyType", is("Witchcraft")));

        // Quick verdict update (PATCH)
        mockMvc.perform(patch("/api/v1/heretics/" + firstId + "/verdict")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verdict\":\"Exile\",\"status\":\"CONVICTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict", is("Exile")))
                .andExpect(jsonPath("$.status", is("CONVICTED")));

        // Inquisitor cannot DELETE heretic -> 403 flat ApiError
        mockMvc.perform(delete("/api/v1/heretics/" + firstId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        // Admin deletes heretic -> 204, then GET -> 404
        mockMvc.perform(delete("/api/v1/heretics/" + firstId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/heretics/" + firstId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void shouldReturnFlat400ForInvalidPayloadAnd404ForMissingHeretic() throws Exception {
        mockMvc.perform(post("/api/v1/heretics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": "Doe",
                                  "age": 250,
                                  "baptized": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("age:")))
                .andExpect(jsonPath("$.path", is("/api/v1/heretics")));

        mockMvc.perform(get("/api/v1/heretics/99999")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.path", is("/api/v1/heretics/99999")));
    }
}
