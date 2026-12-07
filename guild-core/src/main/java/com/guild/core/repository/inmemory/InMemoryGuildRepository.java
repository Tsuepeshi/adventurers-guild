package com.guild.core.repository.inmemory;

import com.guild.core.model.Guild;
import com.guild.core.repository.GuildRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryGuildRepository implements GuildRepository {
    private final Map<Long, Guild> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Guild save(Guild guild) {
        if (guild.getId() == null) {
            guild.setId(idGenerator.getAndIncrement());
        }
        storage.put(guild.getId(), guild);
        return guild;
    }

    @Override
    public Optional<Guild> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Guild> findAll() {
        return new ArrayList<>(storage.values());
    }
}
