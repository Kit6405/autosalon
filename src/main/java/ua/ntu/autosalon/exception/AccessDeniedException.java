package ua.ntu.autosalon.exception;

/** The current user is not allowed to perform the operation (mapped to HTTP 403). */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
