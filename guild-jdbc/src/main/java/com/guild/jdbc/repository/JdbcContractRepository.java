package com.guild.jdbc.repository;

import com.guild.core.model.Contract;
import com.guild.core.repository.ContractRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcContractRepository implements ContractRepository {

    private final ConnectionManager connectionManager;

    public JdbcContractRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Contract save(Contract contract) {
        if (contract.getId() == null) {
            String sql = """
                    INSERT INTO contracts (hero_id, quest_id, signed_at, completed)
                    VALUES (?, ?, ?, ?) RETURNING id
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, contract.getHeroId());
                ps.setLong(2, contract.getQuestId());
                ps.setTimestamp(3, Timestamp.valueOf(contract.getSignedAt()));
                ps.setBoolean(4, contract.isCompleted());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        contract.setId(rs.getLong("id"));
                    }
                }
                return contract;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при создании контракта", e);
            }
        } else {
            String sql = """
                    UPDATE contracts
                    SET hero_id = ?, quest_id = ?, signed_at = ?, completed = ?
                    WHERE id = ?
                    """;
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, contract.getHeroId());
                ps.setLong(2, contract.getQuestId());
                ps.setTimestamp(3, Timestamp.valueOf(contract.getSignedAt()));
                ps.setBoolean(4, contract.isCompleted());
                ps.setLong(5, contract.getId());
                ps.executeUpdate();
                return contract;
            } catch (SQLException e) {
                throw new RuntimeException("Ошибка при обновлении контракта", e);
            }
        }
    }

    @Override
    public Optional<Contract> findById(Long id) {
        String sql = "SELECT id, hero_id, quest_id, signed_at, completed FROM contracts WHERE id = ?";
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
            throw new RuntimeException("Ошибка при поиске контракта по id=" + id, e);
        }
    }

    @Override
    public List<Contract> findAll() {
        String sql = "SELECT id, hero_id, quest_id, signed_at, completed FROM contracts ORDER BY id";
        List<Contract> contracts = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                contracts.add(mapRow(rs));
            }
            return contracts;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка контрактов", e);
        }
    }

    @Override
    public List<Contract> findByHeroId(Long heroId) {
        String sql = "SELECT id, hero_id, quest_id, signed_at, completed FROM contracts WHERE hero_id = ? ORDER BY id";
        List<Contract> contracts = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, heroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contracts.add(mapRow(rs));
                }
            }
            return contracts;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске контрактов героя id=" + heroId, e);
        }
    }

    private Contract mapRow(ResultSet rs) throws SQLException {
        return new Contract(
                rs.getLong("id"),
                rs.getLong("hero_id"),
                rs.getLong("quest_id"),
                rs.getTimestamp("signed_at").toLocalDateTime(),
                rs.getBoolean("completed")
        );
    }
}
