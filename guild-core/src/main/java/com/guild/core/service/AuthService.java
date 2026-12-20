package com.guild.core.service;

import com.guild.core.model.User;
import com.guild.core.repository.UserRepository;
import com.guild.core.security.PasswordHasher;

import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User authenticate(String login, String password) {
        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Введите логин и пароль.");
        }
        User user = userRepository.findByLogin(login.trim())
                .orElseThrow(() -> new IllegalArgumentException("Неверный логин или пароль."));
        if (!PasswordHasher.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный логин или пароль.");
        }
        return user;
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
