package ua.ntu.autosalon.model;

public enum Role {
    ADMIN("Адміністратор"), MANAGER("Менеджер"), CLIENT("Клієнт");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
