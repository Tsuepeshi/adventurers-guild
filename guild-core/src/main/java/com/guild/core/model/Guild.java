package com.guild.core.model;

public class Guild {
    private Long id;
    private String city;
    private int reputation;

    public Guild() {}

    public Guild(Long id, String city, int reputation) {
        this.id = id;
        this.city = city;
        this.reputation = reputation;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getReputation() { return reputation; }
    public void setReputation(int reputation) { this.reputation = reputation; }

    @Override
    public String toString() {
        return String.format("Guild{id=%d, city='%s', reputation=%d}", id, city, reputation);
    }
}
