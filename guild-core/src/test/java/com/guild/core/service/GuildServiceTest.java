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
    void assignQuestChecksRankAndOpenStatus() {
        Hero rankDHero = service.registerHero("Новичок", HeroClass.ROGUE, 5, guild.getId());
        Quest rankB = service.createQuest("Охота на мантикору", QuestRank.B, 300, guild.getId());

        // Герой ранга D может брать D и C, но не может взять квест ранга B (требуется минимум C)
        assertThrows(IllegalStateException.class,
                () -> service.assignQuest(rankDHero.getId(), rankB.getId()));

        Hero rankCHero = service.registerHero("Ветеран", HeroClass.WARRIOR, 5, guild.getId());
        rankCHero.setRank(HeroRank.C);
        Contract contract = service.assignQuest(rankCHero.getId(), rankB.getId());

        assertFalse(contract.isCompleted());
        assertEquals(QuestStatus.IN_PROGRESS, service.getAllQuests().get(0).getStatus());

        // Повторная выдача уже взятого квеста запрещена
        assertThrows(IllegalStateException.class,
                () -> service.assignQuest(rankCHero.getId(), rankB.getId()));
    }

    @Test
    void completeContractAccumulatesExperienceWithoutAutoPromotion() {
        Hero hero = service.registerHero("Артур", HeroClass.WARRIOR, 5, guild.getId());
        Quest questD1 = service.createQuest("Охрана обоза", QuestRank.D, 40, guild.getId());
        Quest questD2 = service.createQuest("Зачистка руин", QuestRank.D, 60, guild.getId());

        Contract first = service.assignQuest(hero.getId(), questD1.getId());
        service.completeContract(first.getId());

        assertEquals(90, hero.getGold());
        assertEquals(6, hero.getLevel());
        assertEquals(50, hero.getExperience());
        assertEquals(HeroRank.D, hero.getRank());
        assertFalse(service.canPromoteHero(hero.getId()));

        Contract second = service.assignQuest(hero.getId(), questD2.getId());
        service.completeContract(second.getId());

        assertEquals(150, hero.getGold());
        assertEquals(7, hero.getLevel());
        assertEquals(100, hero.getExperience());
        assertEquals(HeroRank.D, hero.getRank());
        assertTrue(service.canPromoteHero(hero.getId()));
    }

    @Test
    void guildWorkerPromotesEligibleHeroAndCarriesOverExcessExperience() {
        Hero hero = service.registerHero("Мерлин", HeroClass.MAGE, 5, guild.getId());
        // Выполняем 3 квеста ранга D (3 * 50 = 150 XP; для повышения D -> C нужно 100 XP, остаток 50 XP)
        for (int i = 1; i <= 3; i++) {
            Quest q = service.createQuest("Поручение #" + i, QuestRank.D, 50, guild.getId());
            Contract c = service.assignQuest(hero.getId(), q.getId());
            service.completeContract(c.getId());
        }

        List<Hero> eligible = service.getHeroesEligibleForPromotion();
        assertEquals(1, eligible.size());
        assertEquals(hero.getId(), eligible.get(0).getId());

        Hero promoted = service.promoteHero(hero.getId());
        assertEquals(HeroRank.C, promoted.getRank());
        assertEquals(50, promoted.getExperience());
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
