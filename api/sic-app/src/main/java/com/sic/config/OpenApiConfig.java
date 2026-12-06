package com.sic.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Springdoc OpenAPI 3 configuration exposing Swagger UI metadata and JWT Bearer authentication scheme.
 *
 * @brief Configures OpenAPI specification metadata and bearerAuth security scheme.
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    /** Name of the HTTP Bearer JWT security scheme referenced in Swagger UI. */
    public static final String BEARER_SCHEME_NAME = "bearerAuth";

    /**
     * Creates the OpenAPI specification bean with API metadata and HTTP Bearer JWT security support.
     *
     * @brief Register customized OpenAPI definition for Spanish Inquisition CMS.
     * @return Configured OpenAPI instance.
     */
    @Bean
    OpenAPI spanishInquisitionOpenApi() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .name(BEARER_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT access token obtained from POST /api/v1/auth/login");

        return new OpenAPI()
                .info(new Info()
                        .title("Spanish Inquisition CMS API")
                        .version("1.0.0")
                        .description("REST API for heretic registration, sins registry, interrogations, "
                                + "room inventory, and verdict statistics."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME_NAME, bearerScheme));
    }
}
