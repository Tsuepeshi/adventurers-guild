package com.guild.core.model;

public class Trophy {
    private Long id;
    private String name;
    private TrophyRarity rarity;
    private int estimatedValue;
    private Long ownerHeroId;

    public Trophy() {}

    public Trophy(Long id, String name, TrophyRarity rarity, int estimatedValue, Long ownerHeroId) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.estimatedValue = estimatedValue;
        this.ownerHeroId = ownerHeroId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public TrophyRarity getRarity() { return rarity; }
    public void setRarity(TrophyRarity rarity) { this.rarity = rarity; }
    public int getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(int estimatedValue) { this.estimatedValue = estimatedValue; }
    public Long getOwnerHeroId() { return ownerHeroId; }
    public void setOwnerHeroId(Long ownerHeroId) { this.ownerHeroId = ownerHeroId; }

    @Override
    public String toString() {
        return String.format("Trophy{id=%d, name='%s', rarity=%s, value=%d, ownerHeroId=%d}",
                id, name, rarity, estimatedValue, ownerHeroId);
    }
}
