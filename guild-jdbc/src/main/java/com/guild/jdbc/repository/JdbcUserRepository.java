package com.guild.jdbc.repository;

import com.guild.core.model.User;
import com.guild.core.model.UserRole;
import com.guild.core.repository.UserRepository;
import com.guild.jdbc.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    private final ConnectionManager connectionManager;

    public JdbcUserRepository(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<User> findByLogin(String login) {
        String sql = "SELECT id, login, password_hash, role, hero_id FROM users WHERE LOWER(login) = LOWER(?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске пользователя по логину " + login, e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, login, password_hash, role, hero_id FROM users WHERE id = ?";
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
            throw new RuntimeException("Ошибка при поиске пользователя по id=" + id, e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, login, password_hash, role, hero_id FROM users ORDER BY id";
        List<User> users = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка пользователей", e);
        }
    }

    @Override
    public User save(User user) {
        try (Connection conn = connectionManager.getConnection()) {
            if (user.getId() == null) {
                String sql = """
                        INSERT INTO users (login, password_hash, role, hero_id)
                        VALUES (?, ?, ?, ?) RETURNING id
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user.getLogin());
                    ps.setString(2, user.getPasswordHash());
                    ps.setString(3, user.getRole().name());
                    if (user.getHeroId() == null) {
                        ps.setNull(4, java.sql.Types.BIGINT);
                    } else {
                        ps.setLong(4, user.getHeroId());
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            user.setId(rs.getLong("id"));
                        }
                    }
                }
            } else {
                String sql = "UPDATE users SET login = ?, password_hash = ?, role = ?, hero_id = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user.getLogin());
                    ps.setString(2, user.getPasswordHash());
                    ps.setString(3, user.getRole().name());
                    if (user.getHeroId() == null) {
                        ps.setNull(4, java.sql.Types.BIGINT);
                    } else {
                        ps.setLong(4, user.getHeroId());
                    }
                    ps.setLong(5, user.getId());
                    ps.executeUpdate();
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при сохранении пользователя", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        long heroIdValue = rs.getLong("hero_id");
        Long heroId = rs.wasNull() ? null : heroIdValue;
        return new User(
                rs.getLong("id"),
                rs.getString("login"),
                rs.getString("password_hash"),
                UserRole.valueOf(rs.getString("role")),
                heroId
        );
    }
}
