package ua.ntu.autosalon.model;

public class CarModel {
    private Long id;
    private Brand brand;
    private String name;
    private BodyType bodyType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BodyType getBodyType() { return bodyType; }
    public void setBodyType(BodyType bodyType) { this.bodyType = bodyType; }

    public String getFullName() {
        return (brand == null ? "" : brand.getName() + " ") + name;
    }
}
