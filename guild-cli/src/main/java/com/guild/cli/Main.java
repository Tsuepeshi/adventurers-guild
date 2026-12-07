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
        GuildService guildService = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);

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

        CommandFactory commandFactory = new CommandFactory(guildService);
        new ConsoleApp(commandFactory).run();
    }
}
