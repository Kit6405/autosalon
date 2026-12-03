package ua.ntu.autosalon.model;

public enum Transmission {
    MANUAL("Механічна"), AUTOMATIC("Автоматична");

    private final String label;

    Transmission(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
