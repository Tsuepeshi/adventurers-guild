package com.guild.core.model;

import java.util.Optional;

public enum HeroRank {
    D(100),
    C(250),
    B(500),
    A(1000),
    S(0);

    private final int requiredExperienceForNext;

    HeroRank(int requiredExperienceForNext) {
        this.requiredExperienceForNext = requiredExperienceForNext;
    }

    public int getRequiredExperienceForNext() {
        return requiredExperienceForNext;
    }

    public boolean hasNext() {
        return this != S;
    }

    public Optional<HeroRank> next() {
        return switch (this) {
            case D -> Optional.of(C);
            case C -> Optional.of(B);
            case B -> Optional.of(A);
            case A -> Optional.of(S);
            case S -> Optional.empty();
        };
    }
    public boolean canAccept(QuestRank questRank) {
        return this.ordinal() >= questRank.getMinRequiredRank().ordinal();
    }
}
