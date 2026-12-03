package ua.ntu.autosalon.model;

public enum BodyType {
    SEDAN("Седан"), HATCHBACK("Хетчбек"), WAGON("Універсал"), SUV("Позашляховик"),
    COUPE("Купе"), MINIVAN("Мінівен"), PICKUP("Пікап");

    private final String label;

    BodyType(String label) {
        this.label = label;
    }

    /** Human readable (Ukrainian) name used in JSP pages. */
    public String getLabel() {
        return label;
    }
}
