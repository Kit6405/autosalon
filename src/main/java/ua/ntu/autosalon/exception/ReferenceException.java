package ua.ntu.autosalon.exception;

/** A FOREIGN KEY constraint was violated (MySQL errors 1451/1452). */
public class ReferenceException extends DaoException {
    public ReferenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
