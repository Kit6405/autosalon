package ua.ntu.autosalon.exception;

/** Unchecked wrapper for any data-access failure (SQLException is never leaked above the DAO layer). */
public class DaoException extends RuntimeException {
    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
