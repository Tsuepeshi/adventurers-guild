package com.guild.core.repository;

import com.guild.core.model.Hero;
import java.util.List;
import java.util.Optional;

public interface HeroRepository {
    Hero save(Hero hero);
    Optional<Hero> findById(Long id);
    List<Hero> findAll();
    void deleteById(Long id);
}
