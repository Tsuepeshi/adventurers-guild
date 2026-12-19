package com.guild.migration;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MigrationRunnerTest {

    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5433/guild_db");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "guild_user");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "guild_password");

    @BeforeAll
    static void checkDatabaseAvailable() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Assumptions.assumeTrue(conn.isValid(2));
        } catch (SQLException e) {
            Assumptions.abort("PostgreSQL недоступен для интеграционного теста миграций: " + e.getMessage());
        }
    }

    @Test
    void migrateShouldCreateSchemaAndBeIdempotent() throws SQLException {
        MigrationRunner runner = new MigrationRunner(URL, USER, PASSWORD);

        // Первый запуск
        assertDoesNotThrow(runner::migrate);
        // Повторный запуск не должен падать или дублировать миграции
        assertDoesNotThrow(runner::migrate);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement("SELECT version FROM schema_migrations ORDER BY version");
             ResultSet rs = ps.executeQuery()) {

            List<String> versions = new ArrayList<>();
            while (rs.next()) {
                versions.add(rs.getString("version"));
            }
            assertEquals(List.of("V1", "V2"), versions, "Должны быть применены ровно V1 и V2 без дублей");
        }
    }
}
