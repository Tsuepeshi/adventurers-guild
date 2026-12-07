package com.guild.core.model;

public class Quest {
    private Long id;
    private String title;
    private QuestRank rank;
    private int rewardGold;
    private QuestStatus status;
    private Long guildId;

    public Quest() {}

    public Quest(Long id, String title, QuestRank rank, int rewardGold, QuestStatus status, Long guildId) {
        this.id = id;
        this.title = title;
        this.rank = rank;
        this.rewardGold = rewardGold;
        this.status = status;
        this.guildId = guildId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public QuestRank getRank() { return rank; }
    public void setRank(QuestRank rank) { this.rank = rank; }
    public int getRewardGold() { return rewardGold; }
    public void setRewardGold(int rewardGold) { this.rewardGold = rewardGold; }
    public QuestStatus getStatus() { return status; }
    public void setStatus(QuestStatus status) { this.status = status; }
    public Long getGuildId() { return guildId; }
    public void setGuildId(Long guildId) { this.guildId = guildId; }

    @Override
    public String toString() {
        return String.format("Quest{id=%d, title='%s', rank=%s (min lvl %d, +%d exp), reward=%d, status=%s, guildId=%d}",
                id, title, rank, rank.getMinRequiredLevel(), rank.getExperienceReward(), rewardGold, status, guildId);
    }
}
