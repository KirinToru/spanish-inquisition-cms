package com.sic;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying Spring context startup, Flyway V1/V2 migrations, and Hibernate validate mode.
 *
 * @brief Verifies application bootstrap, Flyway schema migrations, and database table creation.
 */
class ApplicationContextIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldLoadContextAndApplyFlywayMigrationsV1AndV2() {
        List<String> appliedVersions = Arrays.stream(flyway.info().applied())
                .map(MigrationInfo::getVersion)
                .map(Object::toString)
                .toList();

        assertThat(appliedVersions).containsExactly("1", "2");

        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class
        );

        assertThat(tables).contains(
                "users",
                "refresh_tokens",
                "inquisitors",
                "sins",
                "heretics",
                "interrogation_rooms",
                "inventory_items",
                "heretic_sins",
                "interrogations",
                "room_inventory",
                "interrogation_records"
        );
    }
}
