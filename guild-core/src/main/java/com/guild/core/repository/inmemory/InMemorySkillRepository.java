package com.guild.core.repository.inmemory;

import com.guild.core.model.Skill;
import com.guild.core.repository.HeroRepository;
import com.guild.core.repository.SkillRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemorySkillRepository implements SkillRepository {
    private final Map<Long, Skill> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final HeroRepository heroRepository;

    public InMemorySkillRepository(HeroRepository heroRepository) {
        this.heroRepository = heroRepository;
    }

    @Override
    public Skill save(Skill skill) {
        if (skill.getId() == null) {
            skill.setId(idGenerator.getAndIncrement());
        }
        storage.put(skill.getId(), skill);
        return skill;
    }

    @Override
    public Optional<Skill> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Skill> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void assignSkillToHero(Long heroId, Long skillId) {
        heroRepository.findById(heroId).ifPresent(hero -> {
            hero.getSkillIds().add(skillId);
            heroRepository.save(hero);
        });
    }

    @Override
    public List<Skill> findSkillsByHeroId(Long heroId) {
        return heroRepository.findById(heroId)
                .map(hero -> hero.getSkillIds().stream()
                        .map(storage::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }
}
