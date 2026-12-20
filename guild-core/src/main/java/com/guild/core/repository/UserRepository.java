package com.guild.core.repository;

import com.guild.core.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByLogin(String login);
    Optional<User> findById(Long id);
    List<User> findAll();
    User save(User user);
}
