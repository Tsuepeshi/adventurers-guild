package com.guild.core.repository;

import com.guild.core.model.Guild;
import java.util.List;
import java.util.Optional;

public interface GuildRepository {
    Guild save(Guild guild);
    Optional<Guild> findById(Long id);
    List<Guild> findAll();
}
