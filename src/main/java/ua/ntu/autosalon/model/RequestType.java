package ua.ntu.autosalon.model;

public enum RequestType {
    TEST_DRIVE("Тест-драйв"), PURCHASE("Купівля");

    private final String label;

    RequestType(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
