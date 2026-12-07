package com.guild.core.repository.inmemory;

import com.guild.core.model.Quest;
import com.guild.core.repository.QuestRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryQuestRepository implements QuestRepository {
    private final Map<Long, Quest> storage = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Quest save(Quest quest) {
        if (quest.getId() == null) {
            quest.setId(idGenerator.getAndIncrement());
        }
        storage.put(quest.getId(), quest);
        return quest;
    }

    @Override
    public Optional<Quest> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Quest> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
