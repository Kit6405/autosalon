package ua.ntu.autosalon.model;

public enum PaymentMethod {
    CASH("Готівка"), CARD("Картка"), CREDIT("Кредит");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
