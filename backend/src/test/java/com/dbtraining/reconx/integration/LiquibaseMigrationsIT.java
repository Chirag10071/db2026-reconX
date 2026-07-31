package com.dbtraining.reconx.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ============================================================================
 * TICKET-ADV079 — Verify Liquibase ran on a fresh DB
 * ============================================================================
 * Proves that every Liquibase changeset applies cleanly against an empty
 * Postgres and that seed data lands correctly.
 * ============================================================================
 */
@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
class LiquibaseMigrationsIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void liquibase_applied_all_expected_changesets() {
        Integer applied = jdbc.queryForObject(
                "SELECT COUNT(*) FROM databasechangelog", Integer.class);
        // Day 1 = 9 changesets (init + schema + seed + views + audit)
        // Day 4 = +3 Envers tables. Day 5 = +1 deleted_at column. Total expected >= 13.
        assertThat(applied).isGreaterThanOrEqualTo(13);

        Integer trades = jdbc.queryForObject(
                "SELECT COUNT(*) FROM trades WHERE deleted_at IS NULL", Integer.class);
        // seed_data.sql should insert at least 10 trades
        assertThat(trades).isGreaterThanOrEqualTo(10);
    }

    @Test
    void envers_tables_exist() {
        // Verify TICKET-ADV052 Envers tables
        Integer revinoCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'revinfo'",
                Integer.class);
        assertThat(revinoCount).isEqualTo(1);

        Integer tradesAudCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'trades_aud'",
                Integer.class);
        assertThat(tradesAudCount).isEqualTo(1);
    }

    @Test
    void required_tables_exist() {
        // Verify core schema from Day 1/4
        String[] requiredTables = {
                "trades", "instruments", "counterparties",
                "recon_breaks", "audit_log", "users",
                "revinfo", "trades_aud"
        };

        for (String table : requiredTables) {
            Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = ?",
                    Integer.class, table);
            assertThat(count)
                    .as("Table %s should exist", table)
                    .isEqualTo(1);
        }
    }

    @Test
    void seed_users_exist() {
        // Verify TICKET-ADV017 seed users
        Integer userCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE enabled = true",
                Integer.class);
        assertThat(userCount).isGreaterThanOrEqualTo(4);  // admin, trader, viewer, analyst
    }
}
