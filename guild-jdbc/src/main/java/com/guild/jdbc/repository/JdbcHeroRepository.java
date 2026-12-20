package com.guild.jdbc.repository;

import com.guild.core.model.Hero;
import com.guild.core.model.HeroClass;
import com.guild.core.model.HeroRank;
import com.guild.core.repository.HeroRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.*;

public class JdbcHeroRepository implements HeroRepository {

    private final ConnectionManager connectionManager;

    public JdbcHeroRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Hero save(Hero hero) {
        try (Connection conn = connectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (hero.getId() == null) {
                    String insertSql = """
                            INSERT INTO heroes (name, hero_class, level, gold, rank, experience, guild_id)
                            VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                        ps.setString(1, hero.getName());
                        ps.setString(2, hero.getHeroClass().name());
                        ps.setInt(3, hero.getLevel());
                        ps.setInt(4, hero.getGold());
                        ps.setString(5, hero.getRank().name());
                        ps.setInt(6, hero.getExperience());
                        ps.setLong(7, hero.getGuildId());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                hero.setId(rs.getLong("id"));
                            }
                        }
                    }
                } else {
                    String updateSql = """
                            UPDATE heroes
                            SET name = ?, hero_class = ?, level = ?, gold = ?, rank = ?, experience = ?, guild_id = ?
                            WHERE id = ?
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, hero.getName());
                        ps.setString(2, hero.getHeroClass().name());
                        ps.setInt(3, hero.getLevel());
                        ps.setInt(4, hero.getGold());
                        ps.setString(5, hero.getRank().name());
                        ps.setInt(6, hero.getExperience());
                        ps.setLong(7, hero.getGuildId());
                        ps.setLong(8, hero.getId());
                        ps.executeUpdate();
                    }
                }
                syncHeroSkills(conn, hero);
                conn.commit();
                return hero;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении героя", e);
        }
    }

    @Override
    public Optional<Hero> findById(Long id) {
        String sql = "SELECT id, name, hero_class, level, gold, rank, experience, guild_id FROM heroes WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Hero hero = mapRow(rs);
                    hero.setSkillIds(loadSkillIds(conn, hero.getId()));
                    return Optional.of(hero);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске героя по id=" + id, e);
        }
    }

    @Override
    public List<Hero> findAll() {
        String sql = "SELECT id, name, hero_class, level, gold, rank, experience, guild_id FROM heroes ORDER BY id";
        List<Hero> heroes = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Hero hero = mapRow(rs);
                hero.setSkillIds(loadSkillIds(conn, hero.getId()));
                heroes.add(hero);
            }
            return heroes;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка героев", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM heroes WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении героя id=" + id, e);
        }
    }

    private void syncHeroSkills(Connection conn, Hero hero) throws SQLException {
        try (PreparedStatement delPs = conn.prepareStatement("DELETE FROM hero_skills WHERE hero_id = ?")) {
            delPs.setLong(1, hero.getId());
            delPs.executeUpdate();
        }
        if (hero.getSkillIds() != null && !hero.getSkillIds().isEmpty()) {
            String insSql = "INSERT INTO hero_skills (hero_id, skill_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
            try (PreparedStatement insPs = conn.prepareStatement(insSql)) {
                for (Long skillId : hero.getSkillIds()) {
                    insPs.setLong(1, hero.getId());
                    insPs.setLong(2, skillId);
                    insPs.addBatch();
                }
                insPs.executeBatch();
            }
        }
    }

    private Set<Long> loadSkillIds(Connection conn, Long heroId) throws SQLException {
        Set<Long> skillIds = new LinkedHashSet<>();
        String sql = "SELECT skill_id FROM hero_skills WHERE hero_id = ? ORDER BY skill_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, heroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skillIds.add(rs.getLong("skill_id"));
                }
            }
        }
        return skillIds;
    }

    private Hero mapRow(ResultSet rs) throws SQLException {
        return new Hero(
                rs.getLong("id"),
                rs.getString("name"),
                HeroClass.valueOf(rs.getString("hero_class")),
                rs.getInt("level"),
                rs.getInt("gold"),
                rs.getLong("guild_id"),
                HeroRank.valueOf(rs.getString("rank")),
                rs.getInt("experience")
        );
    }
}
