package com.guild.core.model;

import java.time.LocalDateTime;

public class Contract {
    private Long id;
    private Long heroId;
    private Long questId;
    private LocalDateTime signedAt;
    private boolean completed;

    public Contract() {}

    public Contract(Long id, Long heroId, Long questId, LocalDateTime signedAt, boolean completed) {
        this.id = id;
        this.heroId = heroId;
        this.questId = questId;
        this.signedAt = signedAt;
        this.completed = completed;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getHeroId() { return heroId; }
    public void setHeroId(Long heroId) { this.heroId = heroId; }
    public Long getQuestId() { return questId; }
    public void setQuestId(Long questId) { this.questId = questId; }
    public LocalDateTime getSignedAt() { return signedAt; }
    public void setSignedAt(LocalDateTime signedAt) { this.signedAt = signedAt; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public String toString() {
        return String.format("Contract{id=%d, heroId=%d, questId=%d, signedAt=%s, completed=%s}",
                id, heroId, questId, signedAt, completed);
    }
}
