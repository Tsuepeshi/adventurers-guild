package com.guild.core.service;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GuildServiceTest {

    private GuildService service;
    private Guild guild;

    @BeforeEach
    void setUp() {
        service = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);
        guild = service.createGuild("Штормград", 100);
    }

    @Test
    void registerHeroGrantsStartingGoldAndInitialRankDWithZeroExp() {
        Hero hero = service.registerHero("Артур", HeroClass.WARRIOR, 1, guild.getId());

        assertNotNull(hero.getId());
        assertEquals(50, hero.getGold());
        assertEquals(HeroRank.D, hero.getRank());
        assertEquals(0, hero.getExperience());
    }

    @Test
    void registerHeroRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registerHero("  ", HeroClass.MAGE, 1, guild.getId()));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerHero("Мерлин", HeroClass.MAGE, 0, guild.getId()));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerHero("Мерлин", HeroClass.MAGE, 1, 999L));
    }

    @Test
    void assignQuestChecksLevelAndOpenStatus() {
        Hero novice = service.registerHero("Новичок", HeroClass.ROGUE, 2, guild.getId());
        Quest rankC = service.createQuest("Зачистка логова", QuestRank.C, 120, guild.getId());

        assertThrows(IllegalStateException.class,
                () -> service.assignQuest(novice.getId(), rankC.getId()));

        Hero veteran = service.registerHero("Ветеран", HeroClass.WARRIOR, 5, guild.getId());
        Contract contract = service.assignQuest(veteran.getId(), rankC.getId());

        assertFalse(contract.isCompleted());
        assertEquals(QuestStatus.IN_PROGRESS, service.getAllQuests().get(0).getStatus());

        assertThrows(IllegalStateException.class,
                () -> service.assignQuest(veteran.getId(), rankC.getId()));
    }

    @Test
    void completeContractAccumulatesExperienceWithoutAutoPromotion() {
        Hero hero = service.registerHero("Артур", HeroClass.WARRIOR, 5, guild.getId());
        Quest questD = service.createQuest("Охрана обоза", QuestRank.D, 40, guild.getId());
        Quest questC = service.createQuest("Охота на виверну", QuestRank.C, 150, guild.getId());

        Contract first = service.assignQuest(hero.getId(), questD.getId());
        service.completeContract(first.getId());

        assertEquals(90, hero.getGold());
        assertEquals(6, hero.getLevel());
        assertEquals(50, hero.getExperience());
        assertEquals(HeroRank.D, hero.getRank());
        assertFalse(service.canPromoteHero(hero.getId()));

        Contract second = service.assignQuest(hero.getId(), questC.getId());
        service.completeContract(second.getId());

        assertEquals(240, hero.getGold());
        assertEquals(7, hero.getLevel());
        assertEquals(50 + 120, hero.getExperience());
        assertEquals(HeroRank.D, hero.getRank());
        assertTrue(service.canPromoteHero(hero.getId()));
    }

    @Test
    void guildWorkerPromotesEligibleHeroAndCarriesOverExcessExperience() {
        Hero hero = service.registerHero("Мерлин", HeroClass.MAGE, 5, guild.getId());
        Quest questC = service.createQuest("Снятие проклятия", QuestRank.C, 200, guild.getId());
        Contract contract = service.assignQuest(hero.getId(), questC.getId());
        service.completeContract(contract.getId()); // +120 XP (requires 100 for D -> C)

        List<Hero> eligible = service.getHeroesEligibleForPromotion();
        assertEquals(1, eligible.size());
        assertEquals(hero.getId(), eligible.get(0).getId());

        Hero promoted = service.promoteHero(hero.getId());
        assertEquals(HeroRank.C, promoted.getRank());
        assertEquals(20, promoted.getExperience());
        assertTrue(service.getHeroesEligibleForPromotion().isEmpty());
    }

    @Test
    void promoteHeroFailsWhenInsufficientExpOrAlreadyMaxRank() {
        Hero novice = service.registerHero("Новичок", HeroClass.ROGUE, 1, guild.getId());
        assertThrows(IllegalStateException.class, () -> service.promoteHero(novice.getId()));

        novice.setRank(HeroRank.S);
        novice.setExperience(5000);
        assertFalse(service.canPromoteHero(novice.getId()));
        assertThrows(IllegalStateException.class, () -> service.promoteHero(novice.getId()));
    }
}
