package com.guild.core.repository.inmemory;

import com.guild.core.model.Trophy;
import com.guild.core.repository.TrophyRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryTrophyRepository implements TrophyRepository {
    private final Map<Long, Trophy> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Trophy save(Trophy trophy) {
        if (trophy.getId() == null) {
            trophy.setId(idGenerator.getAndIncrement());
        }
        storage.put(trophy.getId(), trophy);
        return trophy;
    }

    @Override
    public Optional<Trophy> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Trophy> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Trophy> findByOwnerHeroId(Long heroId) {
        return storage.values().stream()
                .filter(t -> Objects.equals(t.getOwnerHeroId(), heroId))
                .collect(Collectors.toList());
    }
}
