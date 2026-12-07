package com.guild.core.repository.inmemory;

import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.Skill;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesTest {

    @Test
    void heroRepositoryGeneratesSequentialIdsAndPreservesInsertionOrder() {
        InMemoryHeroRepository repo = new InMemoryHeroRepository();

        Hero first = repo.save(new Hero(null, "Артур", HeroClass.WARRIOR, 5, 50, 1L));
        Hero second = repo.save(new Hero(null, "Мерлин", HeroClass.MAGE, 10, 50, 1L));

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());

        List<Hero> all = repo.findAll();
        assertEquals(2, all.size());
        assertEquals("Артур", all.get(0).getName());
        assertEquals("Мерлин", all.get(1).getName());

        repo.deleteById(1L);
        assertTrue(repo.findById(1L).isEmpty());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void skillRepositoryAssignsSkillToHero() {
        InMemoryHeroRepository heroRepo = new InMemoryHeroRepository();
        InMemorySkillRepository skillRepo = new InMemorySkillRepository(heroRepo);

        Hero hero = heroRepo.save(new Hero(null, "Лира", HeroClass.ROGUE, 3, 50, 1L));
        Skill stealth = skillRepo.save(new Skill(null, "Скрытность", "STEALTH"));

        skillRepo.assignSkillToHero(hero.getId(), stealth.getId());

        Hero reloaded = heroRepo.findById(hero.getId()).orElseThrow();
        assertTrue(reloaded.getSkillIds().contains(stealth.getId()));
    }
}
