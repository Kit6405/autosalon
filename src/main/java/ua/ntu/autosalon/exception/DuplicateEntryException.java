package ua.ntu.autosalon.exception;

/** A UNIQUE constraint was violated (MySQL error 1062). */
public class DuplicateEntryException extends DaoException {
    public DuplicateEntryException(String message, Throwable cause) {
        super(message, cause);
    }
}
