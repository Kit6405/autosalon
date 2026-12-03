package ua.ntu.autosalon.exception;

/** Wrong e-mail/password or the account is blocked. */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
