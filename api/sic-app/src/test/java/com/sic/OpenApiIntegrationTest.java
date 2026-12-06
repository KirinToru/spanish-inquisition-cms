package com.sic;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests verifying unauthenticated access to OpenAPI 3 JSON and Swagger UI.
 *
 * @brief Verifies /v3/api-docs and /swagger-ui/index.html endpoints without JWT authentication.
 */
class OpenApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldServeOpenApiJsonWithKeyPathsAndBearerAuthWithoutToken() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", notNullValue()))
                .andExpect(jsonPath("$.info.title", is("Spanish Inquisition CMS API")))
                .andExpect(jsonPath("$.info.version", is("1.0.0")))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type", is("http")))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme", is("bearer")))
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/v1/heretics']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/v1/interrogations']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/v1/inventory']", notNullValue()))
                .andExpect(jsonPath("$.paths['/api/v1/statistics/verdicts']", notNullValue()));
    }

    @Test
    void shouldServeSwaggerUiIndexWithoutToken() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
