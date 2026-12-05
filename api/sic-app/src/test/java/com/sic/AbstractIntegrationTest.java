package com.sic;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base class for Spring Boot integration tests backed by a shared PostgreSQL 15 Testcontainer.
 *
 * @brief Shared integration test harness configuring Testcontainers PostgreSQL and JWT test properties.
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
}
