package com.guild.jdbc.repository;

import com.guild.core.model.Quest;
import com.guild.core.model.QuestRank;
import com.guild.core.model.QuestStatus;
import com.guild.core.repository.QuestRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcQuestRepository implements QuestRepository {

    private final ConnectionManager connectionManager;

    public JdbcQuestRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Quest save(Quest quest) {
        if (quest.getId() == null) {
            String sql = """
                    INSERT INTO quests (title, rank, reward_gold, status, guild_id)
                    VALUES (?, ?, ?, ?, ?) RETURNING id
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, quest.getTitle());
                ps.setString(2, quest.getRank().name());
                ps.setInt(3, quest.getRewardGold());
                ps.setString(4, quest.getStatus().name());
                ps.setLong(5, quest.getGuildId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        quest.setId(rs.getLong("id"));
                    }
                }
                return quest;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при создании квеста", e);
            }
        } else {
            String sql = """
                    UPDATE quests
                    SET title = ?, rank = ?, reward_gold = ?, status = ?, guild_id = ?
                    WHERE id = ?
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, quest.getTitle());
                ps.setString(2, quest.getRank().name());
                ps.setInt(3, quest.getRewardGold());
                ps.setString(4, quest.getStatus().name());
                ps.setLong(5, quest.getGuildId());
                ps.setLong(6, quest.getId());
                ps.executeUpdate();
                return quest;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при обновлении квеста", e);
            }
        }
    }

    @Override
    public Optional<Quest> findById(Long id) {
        String sql = "SELECT id, title, rank, reward_gold, status, guild_id FROM quests WHERE id = ?";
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
            throw new RuntimeException("Ошибка при поиске квеста по id=" + id, e);
        }
    }

    @Override
    public List<Quest> findAll() {
        String sql = "SELECT id, title, rank, reward_gold, status, guild_id FROM quests ORDER BY id";
        List<Quest> quests = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                quests.add(mapRow(rs));
            }
            return quests;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка квестов", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM quests WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении квеста id=" + id, e);
        }
    }

    private Quest mapRow(ResultSet rs) throws SQLException {
        return new Quest(
                rs.getLong("id"),
                rs.getString("title"),
                QuestRank.valueOf(rs.getString("rank")),
                rs.getInt("reward_gold"),
                QuestStatus.valueOf(rs.getString("status")),
                rs.getLong("guild_id")
        );
    }
}
