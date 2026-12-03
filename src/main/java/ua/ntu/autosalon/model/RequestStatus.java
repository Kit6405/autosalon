package ua.ntu.autosalon.model;

/** Life cycle of a client request. Allowed transitions are defined in {@link #canTransitionTo}. */
public enum RequestStatus {
    NEW("Нова"), IN_PROGRESS("В роботі"), APPROVED("Підтверджена"),
    REJECTED("Відхилена"), CANCELLED("Скасована"), COMPLETED("Завершена");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** True for statuses from which nothing else can happen. */
    public boolean isClosed() {
        return this == REJECTED || this == CANCELLED || this == COMPLETED;
    }

    public boolean canTransitionTo(RequestStatus target) {
        return switch (this) {
            case NEW -> target == IN_PROGRESS || target == REJECTED || target == CANCELLED;
            case IN_PROGRESS -> target == APPROVED || target == REJECTED || target == CANCELLED;
            case APPROVED -> target == COMPLETED || target == CANCELLED;
            default -> false;
        };
    }
}
