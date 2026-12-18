package com.ngo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class RelationalDatabaseTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createsRequiredTables() {
        List.of(
            "users",
            "volunteer_profiles",
            "skills",
            "volunteer_skills",
            "campaigns",
            "donations",
            "events",
            "event_registrations",
            "notifications"
        ).forEach(table -> assertThat(
            jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class)
        ).isNotNull());
    }
}
