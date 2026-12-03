package ua.ntu.autosalon.exception;

/** A business rule prevents the operation (e.g. the car has already been sold). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
