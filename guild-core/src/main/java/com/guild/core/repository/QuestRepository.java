package com.guild.core.repository;

import com.guild.core.model.Quest;
import java.util.List;
import java.util.Optional;

public interface QuestRepository {
    Quest save(Quest quest);
    Optional<Quest> findById(Long id);
    List<Quest> findAll();
    void deleteById(Long id);
}
