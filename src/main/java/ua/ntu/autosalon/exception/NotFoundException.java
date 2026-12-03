package ua.ntu.autosalon.exception;

/** Requested entity does not exist (mapped to HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
