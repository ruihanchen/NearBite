package com.chendev.nearbite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class SmokeTest extends IntegrationTestBase {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
        // Spring context started + Flyway ran all migrations successfully
    }

    @Test
    void balanceCheckConstraintExists() {
        // CHECK(balance >= 0) is the last line of defense for negative balances, Hibernate validate doesn't
        // check 'CHECK' constraints, only this test catches a missing one
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_balance_non_negative')",
                Boolean.class);
        assertThat(exists).isTrue();
    }
}