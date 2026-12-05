package ua.ntu.autosalon.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsrfTest {
    @Test
    void tokensAreRandomAndLongEnough() {
        String a = Csrf.newToken();
        String b = Csrf.newToken();
        assertNotEquals(a, b);
        assertTrue(a.length() >= 40);
    }

    @Test
    void matchesComparesValuesAndRejectsNulls() {
        String t = Csrf.newToken();
        assertTrue(Csrf.matches(t, t));
        assertFalse(Csrf.matches(t, t + "x"));
        assertFalse(Csrf.matches(null, t));
        assertFalse(Csrf.matches(t, null));
    }
}
