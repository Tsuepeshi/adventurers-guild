package com.guild.core.model;

public enum QuestRank {
    D(HeroRank.D, 50),
    C(HeroRank.D, 120),
    B(HeroRank.C, 250),
    A(HeroRank.B, 500),
    S(HeroRank.A, 1000);

    private final HeroRank minRequiredRank;
    private final int experienceReward;

    QuestRank(HeroRank minRequiredRank, int experienceReward) {
        this.minRequiredRank = minRequiredRank;
        this.experienceReward = experienceReward;
    }

    public HeroRank getMinRequiredRank() {
        return minRequiredRank;
    }

    public int getExperienceReward() {
        return experienceReward;
    }
}