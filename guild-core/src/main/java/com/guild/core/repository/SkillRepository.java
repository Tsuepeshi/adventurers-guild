package com.guild.core.repository;

import com.guild.core.model.Skill;
import java.util.List;
import java.util.Optional;

public interface SkillRepository {
    Skill save(Skill skill);
    Optional<Skill> findById(Long id);
    List<Skill> findAll();
    void assignSkillToHero(Long heroId, Long skillId);
    List<Skill> findSkillsByHeroId(Long heroId);
}
