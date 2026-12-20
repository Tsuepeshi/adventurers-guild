package com.guild.jdbc.repository;

import com.guild.core.model.Skill;
import com.guild.core.repository.SkillRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcSkillRepository implements SkillRepository {

    private final ConnectionManager connectionManager;

    public JdbcSkillRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Skill save(Skill skill) {
        if (skill.getId() == null) {
            String sql = "INSERT INTO skills (name, category) VALUES (?, ?) RETURNING id";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, skill.getName());
                ps.setString(2, skill.getCategory());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        skill.setId(rs.getLong("id"));
                    }
                }
                return skill;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при сохранении навыка", e);
            }
        } else {
            String sql = "UPDATE skills SET name = ?, category = ? WHERE id = ?";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, skill.getName());
                ps.setString(2, skill.getCategory());
                ps.setLong(3, skill.getId());
                ps.executeUpdate();
                return skill;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при обновлении навыка", e);
            }
        }
    }

    @Override
    public Optional<Skill> findById(Long id) {
        String sql = "SELECT id, name, category FROM skills WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске навыка по id=" + id, e);
        }
    }

    @Override
    public List<Skill> findAll() {
        String sql = "SELECT id, name, category FROM skills ORDER BY id";
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                skills.add(mapRow(rs));
            }
            return skills;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка навыков", e);
        }
    }

    @Override
    public void assignSkillToHero(Long heroId, Long skillId) {
        String sql = "INSERT INTO hero_skills (hero_id, skill_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, heroId);
            ps.setLong(2, skillId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при изучении навыка героем", e);
        }
    }

    @Override
    public List<Skill> findSkillsByHeroId(Long heroId) {
        String sql = """
                SELECT s.id, s.name, s.category
                FROM skills s
                JOIN hero_skills hs ON s.id = hs.skill_id
                WHERE hs.hero_id = ?
                ORDER BY s.id
                """;
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, heroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(mapRow(rs));
                }
            }
            return skills;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске навыков героя id=" + heroId, e);
        }
    }

    private Skill mapRow(ResultSet rs) throws SQLException {
        return new Skill(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("category")
        );
    }
}
