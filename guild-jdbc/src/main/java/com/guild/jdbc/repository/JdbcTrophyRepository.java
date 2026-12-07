package com.guild.jdbc.repository;

import com.guild.core.model.Trophy;
import com.guild.core.model.TrophyRarity;
import com.guild.core.repository.TrophyRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTrophyRepository implements TrophyRepository {

    private final ConnectionManager connectionManager;

    public JdbcTrophyRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Trophy save(Trophy trophy) {
        if (trophy.getId() == null) {
            String sql = """
                    INSERT INTO trophies (name, rarity, estimated_value, owner_hero_id)
                    VALUES (?, ?, ?, ?) RETURNING id
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, trophy.getName());
                ps.setString(2, trophy.getRarity().name());
                ps.setInt(3, trophy.getEstimatedValue());
                ps.setLong(4, trophy.getOwnerHeroId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        trophy.setId(rs.getLong("id"));
                    }
                }
                return trophy;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при сохранении трофея", e);
            }
        } else {
            String sql = """
                    UPDATE trophies
                    SET name = ?, rarity = ?, estimated_value = ?, owner_hero_id = ?
                    WHERE id = ?
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, trophy.getName());
                ps.setString(2, trophy.getRarity().name());
                ps.setInt(3, trophy.getEstimatedValue());
                ps.setLong(4, trophy.getOwnerHeroId());
                ps.setLong(5, trophy.getId());
                ps.executeUpdate();
                return trophy;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при обновлении трофея", e);
            }
        }
    }

    @Override
    public Optional<Trophy> findById(Long id) {
        String sql = "SELECT id, name, rarity, estimated_value, owner_hero_id FROM trophies WHERE id = ?";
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
            throw new RuntimeException("Ошибка при поиске трофея по id=" + id, e);
        }
    }

    @Override
    public List<Trophy> findAll() {
        String sql = "SELECT id, name, rarity, estimated_value, owner_hero_id FROM trophies ORDER BY id";
        List<Trophy> trophies = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trophies.add(mapRow(rs));
            }
            return trophies;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка трофеев", e);
        }
    }

    @Override
    public List<Trophy> findByOwnerHeroId(Long heroId) {
        String sql = "SELECT id, name, rarity, estimated_value, owner_hero_id FROM trophies WHERE owner_hero_id = ? ORDER BY id";
        List<Trophy> trophies = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, heroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    trophies.add(mapRow(rs));
                }
            }
            return trophies;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске трофеев героя id=" + heroId, e);
        }
    }

    private Trophy mapRow(ResultSet rs) throws SQLException {
        return new Trophy(
                rs.getLong("id"),
                rs.getString("name"),
                TrophyRarity.valueOf(rs.getString("rarity")),
                rs.getInt("estimated_value"),
                rs.getLong("owner_hero_id")
        );
    }
}
