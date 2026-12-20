package com.guild.jdbc;

import com.guild.core.service.GuildService;
import com.guild.jdbc.repository.*;
import com.guild.migration.MigrationRunner;

public class PostgresGuildServiceFactory {

    public static GuildService create() {
        ConnectionManager connectionManager = new ConnectionManager();

        MigrationRunner migrationRunner = new MigrationRunner(
                connectionManager.getUrl(),
                connectionManager.getUser(),
                connectionManager.getPassword()
        );
        migrationRunner.migrate();

        return new GuildService(
                new JdbcGuildRepository(connectionManager),
                new JdbcHeroRepository(connectionManager),
                new JdbcQuestRepository(connectionManager),
                new JdbcContractRepository(connectionManager),
                new JdbcTrophyRepository(connectionManager),
                new JdbcSkillRepository(connectionManager)
        );
    }
}
