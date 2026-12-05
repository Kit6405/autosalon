package ua.ntu.autosalon.util;

import org.junit.jupiter.api.Test;
import ua.ntu.autosalon.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    @Test
    void emailFormat() {
        assertTrue(Validator.isEmail("ivan.petrenko@example.com"));
        assertFalse(Validator.isEmail("ivan@"));
        assertFalse(Validator.isEmail("ivan example.com"));
        assertFalse(Validator.isEmail(null));
    }

    @Test
    void phoneFormat() {
        assertTrue(Validator.isPhone("+380501234567"));
        assertTrue(Validator.isPhone("0501234567"));
        assertTrue(Validator.isPhone("050 123-45-67"));
        assertFalse(Validator.isPhone("12345"));
        assertFalse(Validator.isPhone("+3805012345678"));
    }

    @Test
    void phoneIsNormalized() {
        assertEquals("+380501234567", Validator.normalizePhone("050 123-45-67"));
        assertEquals("+380501234567", Validator.normalizePhone("+380501234567"));
    }

    @Test
    void vinHas17CharactersWithoutIOQ() {
        assertTrue(Validator.isVin("JTNB11HK5P3000101"));
        assertFalse(Validator.isVin("JTNB11HK5P300010"));   // 16 characters
        assertFalse(Validator.isVin("JTNB11HK5P30001OI"));  // forbidden letters
        assertFalse(Validator.isVin("jtnb11hk5p3000101"));  // lower case
    }

    @Test
    void passwordStrength() {
        assertTrue(Validator.isStrongPassword("Passw0rd1"));
        assertFalse(Validator.isStrongPassword("short1"));
        assertFalse(Validator.isStrongPassword("onlyletters"));
        assertFalse(Validator.isStrongPassword("12345678"));
    }

    @Test
    void collectedErrorsAreThrownTogether() {
        Validator v = new Validator()
                .required("name", " ", "name required")
                .check(false, "age", "age invalid")
                .required("name", "", "second message must be ignored");
        assertTrue(v.hasErrors());
        ValidationException e = assertThrows(ValidationException.class, v::throwIfAny);
        assertEquals(2, e.getErrors().size());
        assertEquals("name required", e.getErrors().get("name"));
    }

    @Test
    void noErrorsNoException() {
        assertDoesNotThrow(() -> new Validator().required("x", "ok", "m").throwIfAny());
    }
}
