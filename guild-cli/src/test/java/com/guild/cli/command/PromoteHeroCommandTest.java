package com.guild.cli.command;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.model.*;
import com.guild.core.service.GuildService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class PromoteHeroCommandTest {

    private GuildService service;
    private Hero hero;

    @BeforeEach
    void setUp() {
        service = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);
        Guild guild = service.createGuild("Новиград", 90);
        hero = service.registerHero("Геральт", HeroClass.WARRIOR, 5, guild.getId());
        Quest quest = service.createQuest("Контракт на грифона", QuestRank.C, 300, guild.getId());
        Contract contract = service.assignQuest(hero.getId(), quest.getId());
        service.completeContract(contract.getId()); // 120 XP -> eligible for C
    }

    @Test
    void promotesHeroWhenGuildWorkerApproves() {
        PromoteHeroCommand command = new PromoteHeroCommand(service);
        Scanner scanner = new Scanner(new ByteArrayInputStream(
                (hero.getId() + "\ny\n").getBytes(StandardCharsets.UTF_8)
        ));

        command.execute(scanner);

        assertEquals(HeroRank.C, hero.getRank());
        assertEquals(20, hero.getExperience());
    }

    @Test
    void keepsRankUnchangedWhenGuildWorkerDeclines() {
        PromoteHeroCommand command = new PromoteHeroCommand(service);
        Scanner scanner = new Scanner(new ByteArrayInputStream(
                (hero.getId() + "\nn\n").getBytes(StandardCharsets.UTF_8)
        ));

        command.execute(scanner);

        assertEquals(HeroRank.D, hero.getRank());
        assertEquals(120, hero.getExperience());
    }
}
