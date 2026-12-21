package com.guild.core.service;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.model.Contract;
import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.Quest;
import com.guild.core.model.QuestRank;
import com.guild.core.model.QuestStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildServiceDeleteQuestTest {

    @Test
    void deleteQuestRemovesQuestWithoutContractsAndRejectsQuestWithContract() {
        GuildService service = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);
        Guild guild = service.createGuild("Штормград", 100);
        Quest freeQuest = service.createQuest("Охрана обоза", QuestRank.D, 40, guild.getId());
        service.deleteQuest(freeQuest.getId());
        assertTrue(service.getAllQuests().isEmpty());

        Hero hero = service.registerHero("Артур", HeroClass.WARRIOR, 5, guild.getId());
        Quest takenQuest = service.createQuest("Зачистка руин", QuestRank.D, 60, guild.getId());
        Contract contract = service.assignQuest(hero.getId(), takenQuest.getId());

        assertEquals(1, service.getAllContracts().size());
        assertEquals(QuestStatus.IN_PROGRESS, takenQuest.getStatus());
        assertThrows(IllegalStateException.class, () -> service.deleteQuest(takenQuest.getId()));
        assertEquals(1, service.getAllQuests().size());
        assertThrows(IllegalArgumentException.class, () -> service.deleteQuest(999L));
        assertEquals(contract.getId(), service.getAllContracts().get(0).getId());
    }
}
