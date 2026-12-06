package com.sic;

import com.sic.config.DevDataSeeder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying that DevDataSeeder populates expected sample rows idempotently.
 *
 * @brief Integration test suite for optional DevDataSeeder.
 */
@TestPropertySource(properties = "sic.dev.seed.enabled=true")
class DevDataSeederIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private DevDataSeeder devDataSeeder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetBefore() {
        cleanDatabase(jdbcTemplate);
    }

    @AfterEach
    void resetAfter() {
        cleanDatabase(jdbcTemplate);
    }

    @Test
    void seedsSampleDatasetOnFirstRunAndSkipsDuplicatesOnRepeat() {
        devDataSeeder.seed();
        assertExpectedRowCounts();

        // Calling seed() a second time must be completely idempotent
        devDataSeeder.seed();
        assertExpectedRowCounts();
    }

    private void assertExpectedRowCounts() {
        assertThat(countRows("users")).isEqualTo(1L);
        assertThat(countRows("inquisitors")).isEqualTo(1L);
        assertThat(countRows("interrogation_rooms")).isEqualTo(2L);
        assertThat(countRows("inventory_items")).isEqualTo(3L);
        assertThat(countRows("room_inventory")).isEqualTo(3L);
        assertThat(countRows("sins")).isEqualTo(3L);
        assertThat(countRows("heretics")).isEqualTo(3L);
        assertThat(countRows("heretic_sins")).isEqualTo(3L);
        assertThat(countRows("interrogations")).isEqualTo(1L);
        assertThat(countRows("interrogation_records")).isEqualTo(1L);
    }

    private long countRows(String table) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return count != null ? count : 0L;
    }
}
