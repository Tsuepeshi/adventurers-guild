package com.guild.core.model;

import java.util.HashSet;
import java.util.Set;

public class Hero {
    private Long id;
    private String name;
    private HeroClass heroClass;
    private int level;
    private int gold;
    private HeroRank rank = HeroRank.D;
    private int experience;
    private Long guildId;
    private Set<Long> skillIds = new HashSet<>();

    public Hero() {}

    public Hero(Long id, String name, HeroClass heroClass, int level, int gold, Long guildId) {
        this(id, name, heroClass, level, gold, guildId, HeroRank.D, 0);
    }

    public Hero(Long id, String name, HeroClass heroClass, int level, int gold, Long guildId, HeroRank rank, int experience) {
        this.id = id;
        this.name = name;
        this.heroClass = heroClass;
        this.level = level;
        this.gold = gold;
        this.guildId = guildId;
        this.rank = rank != null ? rank : HeroRank.D;
        this.experience = experience;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public HeroClass getHeroClass() { return heroClass; }
    public void setHeroClass(HeroClass heroClass) { this.heroClass = heroClass; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }
    public HeroRank getRank() { return rank; }
    public void setRank(HeroRank rank) { this.rank = rank; }
    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }
    public Long getGuildId() { return guildId; }
    public void setGuildId(Long guildId) { this.guildId = guildId; }
    public Set<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(Set<Long> skillIds) { this.skillIds = skillIds; }

    @Override
    public String toString() {
        String expProgress = rank.hasNext()
                ? experience + "/" + rank.getRequiredExperienceForNext()
                : experience + " (MAX)";
        return String.format("Hero{id=%d, name='%s', class=%s, rank=%s, exp=%s, lvl=%d, gold=%d, guildId=%d, skills=%s}",
                id, name, heroClass, rank, expProgress, level, gold, guildId, skillIds);
    }
}
