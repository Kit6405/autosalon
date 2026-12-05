package ua.ntu.autosalon.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import ua.ntu.autosalon.dao.UserDao;
import ua.ntu.autosalon.exception.AuthenticationException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.PasswordHasher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {
    @Mock UserDao users;
    @Mock PasswordHasher hasher;
    AuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AuthService(users, hasher);
    }

    @Test
    void registerCreatesClientWithHashedPassword() {
        when(users.findByEmail("new@test.ua")).thenReturn(Optional.empty());
        when(hasher.hash("Passw0rdX")).thenReturn("HASH");
        when(users.insert(any(User.class))).thenReturn(7L);

        User u = auth.register(" New@Test.ua ", "Іван Петренко", "0501234567", "Passw0rdX", "Passw0rdX");

        assertEquals(7L, u.getId());
        assertEquals(Role.CLIENT, u.getRole());
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).insert(saved.capture());
        assertEquals("new@test.ua", saved.getValue().getEmail());
        assertEquals("HASH", saved.getValue().getPasswordHash());
        assertEquals("+380501234567", saved.getValue().getPhone());
    }

    @Test
    void registerRejectsExistingEmail() {
        when(users.findByEmail("busy@test.ua")).thenReturn(Optional.of(new User()));
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("busy@test.ua", "Іван", "0501234567", "Passw0rdX", "Passw0rdX"));
        assertTrue(e.getErrors().containsKey("email"));
        verify(users, never()).insert(any());
    }

    @Test
    void registerRejectsWeakPasswordAndMismatch() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("a@test.ua", "Іван", "0501234567", "short", "different"));
        assertTrue(e.getErrors().containsKey("password"));
        assertTrue(e.getErrors().containsKey("confirm"));
    }

    @Test
    void loginSucceedsAndHashIsRemovedFromReturnedUser() {
        User stored = new User();
        stored.setId(1L);
        stored.setPasswordHash("HASH");
        stored.setEnabled(true);
        when(users.findByEmail("a@test.ua")).thenReturn(Optional.of(stored));
        when(hasher.matches("pw", "HASH")).thenReturn(true);

        User u = auth.login("A@test.ua", "pw");

        assertSame(stored, u);
        assertNull(u.getPasswordHash());
    }

    @Test
    void loginWithWrongPasswordFails() {
        User stored = new User();
        stored.setId(1L);
        stored.setPasswordHash("HASH");
        when(users.findByEmail("a@test.ua")).thenReturn(Optional.of(stored));
        when(hasher.matches("bad", "HASH")).thenReturn(false);

        AuthenticationException e = assertThrows(AuthenticationException.class, () -> auth.login("a@test.ua", "bad"));
        assertEquals(AuthService.BAD_CREDENTIALS, e.getMessage());
    }

    @Test
    void loginWithUnknownEmailGivesTheSameMessage() {
        when(users.findByEmail("none@test.ua")).thenReturn(Optional.empty());
        when(hasher.hash(any())).thenReturn("DUMMY");
        AuthenticationException e = assertThrows(AuthenticationException.class,
                () -> auth.login("none@test.ua", "pw"));
        assertEquals(AuthService.BAD_CREDENTIALS, e.getMessage());
    }

    @Test
    void blockedUserCannotLogIn() {
        User stored = new User();
        stored.setId(1L);
        stored.setPasswordHash("HASH");
        stored.setEnabled(false);
        when(users.findByEmail("a@test.ua")).thenReturn(Optional.of(stored));
        when(hasher.matches("pw", "HASH")).thenReturn(true);
        assertThrows(AuthenticationException.class, () -> auth.login("a@test.ua", "pw"));
    }
}
