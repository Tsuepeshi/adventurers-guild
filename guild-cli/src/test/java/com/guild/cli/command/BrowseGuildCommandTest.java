package com.guild.cli.command;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.model.*;
import com.guild.core.service.GuildService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class BrowseGuildCommandTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outputCapture;
    private GuildService service;
    private Hero hero;

    @BeforeEach
    void setUp() {
        outputCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputCapture, true, StandardCharsets.UTF_8));

        service = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);
        Guild guild = service.createGuild("Штормград", 100);
        hero = service.registerHero("Артур", HeroClass.WARRIOR, 5, guild.getId());
        Skill skill = service.createSkill("Мастерство меча", "COMBAT");
        service.learnSkill(hero.getId(), skill.getId());

        service.createQuest("Открытый квест", QuestRank.C, 40, guild.getId());
        Quest inProgressQuest = service.createQuest("Квест в работе", QuestRank.C, 120, guild.getId());
        service.assignQuest(hero.getId(), inProgressQuest.getId());
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void filtersOpenQuestsOnQuestBoard() {
        BrowseGuildCommand command = new BrowseGuildCommand(service);
        String input = String.join("\n", "1", "2", "0") + "\n";

        command.execute(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));

        String out = outputCapture.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("ДОСКА КВЕСТОВ: ОТКРЫТЫЕ (1)"));
        assertTrue(out.contains("Открытый квест"));
        assertFalse(out.contains("Квест в работе"));
    }

    @Test
    void showsHeroDossierWithSkillsAndContractsWithoutProgressBar() {
        BrowseGuildCommand command = new BrowseGuildCommand(service);
        String input = String.join("\n", "3", String.valueOf(hero.getId()), "0") + "\n";

        command.execute(new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));

        String out = outputCapture.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("ДОСЬЕ АВАНТЮРИСТА: Артур"));
        assertTrue(out.contains("0/100 XP"));
        assertFalse(out.contains("[#"));
        assertTrue(out.contains("Мастерство меча [COMBAT]"));
        assertTrue(out.contains("Квест в работе [C]"));
    }
}
