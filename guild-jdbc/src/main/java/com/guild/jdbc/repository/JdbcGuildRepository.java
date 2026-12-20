package com.guild.jdbc.repository;

import com.guild.core.model.Guild;
import com.guild.core.repository.GuildRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcGuildRepository implements GuildRepository {

    private final ConnectionManager connectionManager;

    public JdbcGuildRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Guild save(Guild guild) {
        if (guild.getId() == null) {
            String sql = "INSERT INTO guilds (city, reputation) VALUES (?, ?) RETURNING id";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, guild.getCity());
                ps.setInt(2, guild.getReputation());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        guild.setId(rs.getLong("id"));
                    }
                }
                return guild;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при создании филиала гильдии", e);
            }
        } else {
            String sql = "UPDATE guilds SET city = ?, reputation = ? WHERE id = ?";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, guild.getCity());
                ps.setInt(2, guild.getReputation());
                ps.setLong(3, guild.getId());
                ps.executeUpdate();
                return guild;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при обновлении филиала гильдии", e);
            }
        }
    }

    @Override
    public Optional<Guild> findById(Long id) {
        String sql = "SELECT id, city, reputation FROM guilds WHERE id = ?";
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
            throw new RuntimeException("Ошибка при поиске филиала гильдии по id=" + id, e);
        }
    }

    @Override
    public List<Guild> findAll() {
        String sql = "SELECT id, city, reputation FROM guilds ORDER BY id";
        List<Guild> result = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка гильдий", e);
        }
    }

    private Guild mapRow(ResultSet rs) throws SQLException {
        return new Guild(
                rs.getLong("id"),
                rs.getString("city"),
                rs.getInt("reputation")
        );
    }
}
