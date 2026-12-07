package com.guild.core.repository.inmemory;

import com.guild.core.model.Hero;
import com.guild.core.repository.HeroRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryHeroRepository implements HeroRepository {
    private final Map<Long, Hero> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Hero save(Hero hero) {
        if (hero.getId() == null) {
            hero.setId(idGenerator.getAndIncrement());
        }
        storage.put(hero.getId(), hero);
        return hero;
    }

    @Override
    public Optional<Hero> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Hero> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
