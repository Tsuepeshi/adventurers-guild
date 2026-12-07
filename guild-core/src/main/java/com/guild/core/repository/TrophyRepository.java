package com.guild.core.repository;

import com.guild.core.model.Trophy;
import java.util.List;
import java.util.Optional;

public interface TrophyRepository {
    Trophy save(Trophy trophy);
    Optional<Trophy> findById(Long id);
    List<Trophy> findAll();
    List<Trophy> findByOwnerHeroId(Long heroId);
}
