package ua.ntu.autosalon.model;

public enum FuelType {
    PETROL("Бензин"), DIESEL("Дизель"), HYBRID("Гібрид"), ELECTRIC("Електро");

    private final String label;

    FuelType(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
