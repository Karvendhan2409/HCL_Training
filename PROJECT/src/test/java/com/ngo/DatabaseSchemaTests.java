package com.ngo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class DatabaseSchemaTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createsAllRequiredTables() {
        Integer tableCount = jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*)
            FROM INFORMATION_SCHEMA.TABLES
            WHERE TABLE_SCHEMA = 'PUBLIC'
              AND TABLE_NAME IN (
                  'USERS', 'VOLUNTEER_PROFILES', 'SKILLS', 'VOLUNTEER_SKILLS',
                  'CAMPAIGNS', 'DONATIONS', 'EVENTS', 'EVENT_REGISTRATIONS'
              )
            """,
            Integer.class
        );

        assertThat(tableCount).isEqualTo(8);
    }

    @Test
    void createsUniqueEventRegistrationConstraint() {
        Integer constraintCount = jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*)
            FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
            WHERE TABLE_SCHEMA = 'PUBLIC'
              AND TABLE_NAME = 'EVENT_REGISTRATIONS'
              AND CONSTRAINT_NAME = 'UK_EVENT_REGISTRATION'
              AND CONSTRAINT_TYPE = 'UNIQUE'
            """,
            Integer.class
        );

        assertThat(constraintCount).isEqualTo(1);
    }
}
