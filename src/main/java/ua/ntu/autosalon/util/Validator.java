package ua.ntu.autosalon.util;

import ua.ntu.autosalon.exception.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Collects field errors; {@link #throwIfAny()} raises a {@link ValidationException}. */
public class Validator {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^(\\+38)?0\\d{9}$");
    private static final Pattern VIN = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");

    private final Map<String, String> errors = new LinkedHashMap<>();

    public Validator required(String field, String value, String message) {
        if (value == null || value.isBlank()) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    public Validator maxLength(String field, String value, int max, String message) {
        if (value != null && value.length() > max) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    public Validator check(boolean condition, String field, String message) {
        if (!condition) {
            errors.putIfAbsent(field, message);
        }
        return this;
    }

    public static boolean isEmail(String s) {
        return s != null && s.length() <= 120 && EMAIL.matcher(s).matches();
    }

    public static boolean isPhone(String s) {
        return s != null && PHONE.matcher(s.replaceAll("[\\s()-]", "")).matches();
    }

    public static boolean isVin(String s) {
        return s != null && VIN.matcher(s).matches();
    }

    /** At least 8 characters, with at least one letter and one digit. */
    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 8 && s.length() <= 72
                && s.chars().anyMatch(Character::isLetter) && s.chars().anyMatch(Character::isDigit);
    }

    public static String normalizePhone(String s) {
        String digits = s.replaceAll("[\\s()-]", "");
        return digits.startsWith("+38") ? digits : "+38" + digits;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void throwIfAny() {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
