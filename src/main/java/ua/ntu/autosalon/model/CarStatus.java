package ua.ntu.autosalon.model;

public enum CarStatus {
    AVAILABLE("В наявності"), RESERVED("Зарезервовано"), SOLD("Продано");

    private final String label;

    CarStatus(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
