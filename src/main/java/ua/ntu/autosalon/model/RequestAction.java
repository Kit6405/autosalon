package ua.ntu.autosalon.model;

/** Actions a staff member can apply to a client request. */
public enum RequestAction {
    TAKE("Взяти в роботу", RequestStatus.IN_PROGRESS),
    APPROVE("Підтвердити", RequestStatus.APPROVED),
    REJECT("Відхилити", RequestStatus.REJECTED),
    COMPLETE("Завершити", RequestStatus.COMPLETED),
    CANCEL("Скасувати", RequestStatus.CANCELLED);

    private final String label;
    private final RequestStatus target;

    RequestAction(String label, RequestStatus target) {
        this.label = label;
        this.target = target;
    }

    public String getLabel() { return label; }
    public RequestStatus getTarget() { return target; }
}
