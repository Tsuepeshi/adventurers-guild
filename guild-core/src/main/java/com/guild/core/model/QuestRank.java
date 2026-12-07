package com.guild.core.model;

public enum QuestRank {
    D(1, 50),
    C(3, 120),
    B(5, 250),
    A(10, 500),
    S(15, 1000);

    private final int minRequiredLevel;
    private final int experienceReward;

    QuestRank(int minRequiredLevel, int experienceReward) {
        this.minRequiredLevel = minRequiredLevel;
        this.experienceReward = experienceReward;
    }

    public int getMinRequiredLevel() {
        return minRequiredLevel;
    }

    public int getExperienceReward() {
        return experienceReward;
    }
}
