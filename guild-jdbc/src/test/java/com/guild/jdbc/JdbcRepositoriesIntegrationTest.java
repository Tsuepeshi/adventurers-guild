package com.guild.jdbc;

import com.guild.core.model.*;
import com.guild.core.service.GuildService;
import com.guild.jdbc.repository.*;
import com.guild.migration.MigrationRunner;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcRepositoriesIntegrationTest {

    private static ConnectionManager connectionManager;
    private GuildService guildService;
    private JdbcSkillRepository skillRepository;
    private JdbcHeroRepository heroRepository;

    @BeforeAll
    static void init() {
        connectionManager = new ConnectionManager();
        Assumptions.assumeTrue(connectionManager.getUrl().contains("guild_test"),
                "Интеграционный тест требует отдельную тестовую схему guild_test");
        try (Connection conn = connectionManager.getConnection()) {
            Assumptions.assumeTrue(conn.isValid(2));
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE SCHEMA IF NOT EXISTS guild_test");
            }
        } catch (SQLException e) {
            Assumptions.abort("PostgreSQL недоступен: " + e.getMessage());
        }

        new MigrationRunner(
                connectionManager.getUrl(),
                connectionManager.getUser(),
                connectionManager.getPassword()
        ).migrate();
    }

    @BeforeEach
    void setUp() throws SQLException {
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE trophies, contracts, hero_skills, quests, heroes, skills, guilds RESTART IDENTITY CASCADE");
        }

        skillRepository = new JdbcSkillRepository(connectionManager);
        heroRepository = new JdbcHeroRepository(connectionManager);
        guildService = new GuildService(
                new JdbcGuildRepository(connectionManager),
                heroRepository,
                new JdbcQuestRepository(connectionManager),
                new JdbcContractRepository(connectionManager),
                new JdbcTrophyRepository(connectionManager),
                skillRepository
        );
    }

    @Test
    void shouldPersistEntitiesAndManyToManySkillsInPostgres() {
        Guild guild = guildService.createGuild("Ривия", 90);
        assertNotNull(guild.getId());

        Hero hero = guildService.registerHero("Геральт", HeroClass.WARRIOR, 10, guild.getId());
        Skill igni = guildService.createSkill("Знак Игни", "MAGIC");
        Skill alchemy = guildService.createSkill("Алхимия", "CRAFT");

        guildService.learnSkill(hero.getId(), igni.getId());
        guildService.learnSkill(hero.getId(), alchemy.getId());

        Hero loadedHero = heroRepository.findById(hero.getId()).orElseThrow();
        assertEquals(2, loadedHero.getSkillIds().size());
        assertTrue(loadedHero.getSkillIds().containsAll(List.of(igni.getId(), alchemy.getId())));

        List<Skill> heroSkills = skillRepository.findSkillsByHeroId(hero.getId());
        assertEquals(2, heroSkills.size());
    }

    @Test
    void shouldCompleteFullQuestAndRankPromotionLifecycleInPostgres() {
        Guild guild = guildService.createGuild("Каэр Морхен", 100);
        Hero hero = guildService.registerHero("Цири", HeroClass.ROGUE, 5, guild.getId());
        Quest quest = guildService.createQuest("Тренировка на маятнике", QuestRank.D, 150, guild.getId());

        Contract contract = guildService.assignQuest(hero.getId(), quest.getId());
        assertFalse(contract.isCompleted());

        guildService.completeContract(contract.getId());
        guildService.completeContract(guildService.assignQuest(
                hero.getId(),
                guildService.createQuest("Поручение D-ранга", QuestRank.D, 100, guild.getId()).getId()
        ).getId());

        Hero promoted = guildService.promoteHero(hero.getId());
        assertEquals(HeroRank.C, promoted.getRank());
        assertEquals(0, promoted.getExperience());
        assertEquals(300, promoted.getGold());
    }
}
