package com.guild.core.factory;

import com.guild.core.repository.*;
import com.guild.core.repository.inmemory.*;
import com.guild.core.service.GuildService;

public class ApplicationFactory {

    public enum StorageType {
        IN_MEMORY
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
        };
    }
}
