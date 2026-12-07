package com.guild.core.factory;

import com.guild.core.repository.*;
import com.guild.core.repository.inmemory.*;
import com.guild.core.service.GuildService;

public class ApplicationFactory {

    public enum StorageType {
        IN_MEMORY,
        POSTGRESQL
    }

    public static GuildService createGuildService(StorageType type) {
        return switch (type) {
            case IN_MEMORY -> {
                GuildRepository guildRepo = new InMemoryGuildRepository();
                HeroRepository heroRepo = new InMemoryHeroRepository();
                QuestRepository questRepo = new InMemoryQuestRepository();
                ContractRepository contractRepo = new InMemoryContractRepository();
                TrophyRepository trophyRepo = new InMemoryTrophyRepository();
                SkillRepository skillRepo = new InMemorySkillRepository(heroRepo);
                yield new GuildService(guildRepo, heroRepo, questRepo, contractRepo, trophyRepo, skillRepo);
            }
            case POSTGRESQL -> createPostgresGuildService();
        };
    }

    private static GuildService createPostgresGuildService() {
        try {
            Class<?> factoryClass = Class.forName("com.guild.jdbc.PostgresGuildServiceFactory");
            return (GuildService) factoryClass.getMethod("create").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Модуль guild-jdbc не подключён в classpath для режима POSTGRESQL", e);
        }
    }
}
