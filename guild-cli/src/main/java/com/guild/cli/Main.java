package com.guild.cli;

import com.guild.cli.command.CommandFactory;
import com.guild.core.factory.ApplicationFactory;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.QuestRank;
import com.guild.core.model.Skill;
import com.guild.core.service.GuildService;

public class Main {
    public static void main(String[] args) {
        ApplicationFactory.StorageType storageType = resolveStorageType(args);
        GuildService guildService = ApplicationFactory.createGuildService(storageType);

        if (storageType == ApplicationFactory.StorageType.IN_MEMORY) {
            seedInMemoryData(guildService);
        }

        CommandFactory commandFactory = new CommandFactory(guildService);
        new ConsoleApp(commandFactory).run();
    }

    private static ApplicationFactory.StorageType resolveStorageType(String[] args) {
        String mode = (args.length > 0) ? args[0] : System.getenv("STORAGE_TYPE");
        if ("IN_MEMORY".equalsIgnoreCase(mode)) {
            return ApplicationFactory.StorageType.IN_MEMORY;
        }
        return ApplicationFactory.StorageType.POSTGRESQL;
    }

    private static void seedInMemoryData(GuildService guildService) {
        Guild stormwind = guildService.createGuild("Штормград", 100);
        Guild novigrad = guildService.createGuild("Новиград", 85);

        Skill swordMastery = guildService.createSkill("Мастерство меча", "COMBAT");
        Skill fireball = guildService.createSkill("Огненный шар", "MAGIC");

        Hero arthur = guildService.registerHero("Артур", HeroClass.WARRIOR, 5, stormwind.getId());
        Hero merlin = guildService.registerHero("Мерлин", HeroClass.MAGE, 12, novigrad.getId());

        guildService.learnSkill(arthur.getId(), swordMastery.getId());
        guildService.learnSkill(merlin.getId(), fireball.getId());

        guildService.createQuest("Зачистка подвала от крыс", QuestRank.D, 30, stormwind.getId());
        guildService.createQuest("Охота на Древнего Дракона", QuestRank.A, 1500, novigrad.getId());
    }
}
