package ua.ntu.autosalon.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Invalid user input. Carries messages keyed by form field name. */
public class ValidationException extends RuntimeException {
    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Validation failed: " + errors);
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public ValidationException(String field, String message) {
        this(Map.of(field, message));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
