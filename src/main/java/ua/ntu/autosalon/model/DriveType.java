package ua.ntu.autosalon.model;

public enum DriveType {
    FWD("Передній"), RWD("Задній"), AWD("Повний");

    private final String label;

    DriveType(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
