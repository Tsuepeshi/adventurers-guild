package com.guild.core.service;

import com.guild.core.model.User;
import com.guild.core.model.UserRole;
import com.guild.core.repository.inmemory.InMemoryUserRepository;
import com.guild.core.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        repository.save(new User(null, "worker", PasswordHasher.hash("secret123"), UserRole.WORKER, null));
        authService = new AuthService(repository);
    }

    @Test
    void authenticatesValidCredentialsAndTrimsLogin() {
        User user = authService.authenticate("  worker  ", "secret123");

        assertEquals("worker", user.getLogin());
        assertEquals(UserRole.WORKER, user.getRole());
    }

    @Test
    void loginLookupIsCaseInsensitive() {
        User user = authService.authenticate("WORKER", "secret123");

        assertEquals("worker", user.getLogin());
    }

    @Test
    void rejectsWrongPasswordUnknownLoginAndBlankCredentials() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate("worker", "wrong"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate("unknown", "secret123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate(" ", "secret123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate("worker", ""));
        assertThrows(IllegalArgumentException.class,
                () -> authService.authenticate(null, null));
    }

    @Test
    void passwordHasherMatchesOriginalPasswordAndRejectsInvalidHashes() {
        String hash = PasswordHasher.hash("secret123");

        assertTrue(PasswordHasher.matches("secret123", hash));
        assertFalse(PasswordHasher.matches("another", hash));
        assertFalse(PasswordHasher.matches("secret123", null));
        assertFalse(PasswordHasher.matches("secret123", "not-a-valid-hash"));
    }
}
