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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests covering rooms, equipment items, room inventory assignments, and availability filtering.
 *
 * @brief End-to-end integration tests for /api/v1/rooms and /api/v1/inventory.
 */
class InventoryFlowIntegrationTest extends AbstractIntegrationTest {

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
    void shouldManageRoomsItemsAssignmentsAndAvailableOnlyFiltering() throws Exception {
        long availableRoomId = createAndGetId(
                "/api/v1/rooms",
                inquisitorToken,
                "{\"roomNumber\":\"CELL-A\",\"dungeonLevel\":-1,\"capacity\":3,\"status\":\"AVAILABLE\"}"
        );
        long maintenanceRoomId = createAndGetId(
                "/api/v1/rooms",
                inquisitorToken,
                "{\"roomNumber\":\"CELL-B\",\"dungeonLevel\":-2,\"capacity\":2,\"status\":\"MAINTENANCE\"}"
        );

        // Duplicate room number -> 409
        mockMvc.perform(post("/api/v1/rooms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roomNumber\":\"cell-a\",\"dungeonLevel\":-1,\"capacity\":2}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        long usableItemId = createAndGetId(
                "/api/v1/inventory/items",
                inquisitorToken,
                "{\"itemName\":\"Comfy Chair\",\"category\":\"Persuasion\",\"condition\":\"GOOD\",\"quantity\":4}"
        );
        long brokenItemId = createAndGetId(
                "/api/v1/inventory/items",
                inquisitorToken,
                "{\"itemName\":\"Soft Cushions\",\"category\":\"Persuasion\",\"condition\":\"UNUSABLE\",\"quantity\":2}"
        );

        // Assign both items to available room and usable item to maintenance room
        mockMvc.perform(post("/api/v1/rooms/" + availableRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":" + usableItemId
                                + ",\"quantityAssigned\":2,\"lastInspected\":\"2026-12-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available", is(true)))
                .andExpect(jsonPath("$.roomNumber", is("CELL-A")))
                .andExpect(jsonPath("$.itemName", is("Comfy Chair")));

        // Duplicate room-item assignment -> 409
        mockMvc.perform(post("/api/v1/rooms/" + availableRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":" + usableItemId + ",\"quantityAssigned\":1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        // Missing item ID -> 404
        mockMvc.perform(post("/api/v1/rooms/" + availableRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":99999,\"quantityAssigned\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(post("/api/v1/rooms/" + availableRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":" + brokenItemId + ",\"quantityAssigned\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available", is(false)));

        mockMvc.perform(post("/api/v1/rooms/" + maintenanceRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemId\":" + usableItemId + ",\"quantityAssigned\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.available", is(false)));

        // Aggregated view without filter returns all 3 assignments
        mockMvc.perform(get("/api/v1/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // availableOnly=true returns only the single available entry (CELL-A + Comfy Chair)
        mockMvc.perform(get("/api/v1/inventory")
                        .param("availableOnly", "true")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].roomNumber", is("CELL-A")))
                .andExpect(jsonPath("$[0].itemName", is("Comfy Chair")))
                .andExpect(jsonPath("$[0].available", is(true)));

        // Update assignment quantity
        mockMvc.perform(put("/api/v1/rooms/" + availableRoomId + "/inventory/" + usableItemId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inquisitorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantityAssigned\":3,\"lastInspected\":\"2026-12-05\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantityAssigned", is(3)));

        // Delete assignment as admin -> 204
        mockMvc.perform(delete("/api/v1/rooms/" + availableRoomId + "/inventory/" + brokenItemId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/rooms/" + availableRoomId + "/inventory")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + scribeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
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
