package com.guild.jdbc;

import com.guild.core.service.AuthService;
import com.guild.core.service.GuildService;
import com.guild.jdbc.repository.*;
import com.guild.migration.MigrationRunner;

public class PostgresGuildServiceFactory {

    public static ConnectionManager createConnectionManager() {
        return new ConnectionManager();
    }

    public static void migrate(ConnectionManager connectionManager) {
        MigrationRunner migrationRunner = new MigrationRunner(
                connectionManager.getUrl(),
                connectionManager.getUser(),
                connectionManager.getPassword()
        );
        migrationRunner.migrate();
    }

    public static GuildService create() {
        ConnectionManager connectionManager = createConnectionManager();
        migrate(connectionManager);
        return createGuildService(connectionManager);
    }

    public static GuildService createGuildService(ConnectionManager connectionManager) {
        return new GuildService(
                new JdbcGuildRepository(connectionManager),
                new JdbcHeroRepository(connectionManager),
                new JdbcQuestRepository(connectionManager),
                new JdbcContractRepository(connectionManager),
                new JdbcTrophyRepository(connectionManager),
                new JdbcSkillRepository(connectionManager)
        );
    }

    public static AuthService createAuthService(ConnectionManager connectionManager) {
        return new AuthService(new JdbcUserRepository(connectionManager));
    }
}
