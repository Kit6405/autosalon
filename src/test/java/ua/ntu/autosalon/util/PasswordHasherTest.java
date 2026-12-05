package ua.ntu.autosalon.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashIsNotThePlainPasswordAndVerifies() {
        String hash = hasher.hash("Secret123");
        assertNotEquals("Secret123", hash);
        assertTrue(hash.startsWith("$2"), "BCrypt hashes start with $2");
        assertTrue(hasher.matches("Secret123", hash));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String hash = hasher.hash("Secret123");
        assertFalse(hasher.matches("secret123", hash));
        assertFalse(hasher.matches(null, hash));
        assertFalse(hasher.matches("Secret123", null));
    }

    @Test
    void samePasswordGivesDifferentHashesBecauseOfSalt() {
        assertNotEquals(hasher.hash("Secret123"), hasher.hash("Secret123"));
    }
}
