package ua.ntu.autosalon.model;

import java.math.BigDecimal;
import java.util.Date;

public class Car {
    private Long id;
    private Trim trim;
    private String vin;
    private int productionYear;
    private String color;
    private int mileage;
    private BigDecimal price;
    private CarStatus status = CarStatus.AVAILABLE;
    private String imageUrl;
    private String description;
    private Date createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Trim getTrim() { return trim; }
    public void setTrim(Trim trim) { this.trim = trim; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public int getProductionYear() { return productionYear; }
    public void setProductionYear(int productionYear) { this.productionYear = productionYear; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public CarStatus getStatus() { return status; }
    public void setStatus(CarStatus status) { this.status = status; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    /** "Brand Model Trim" – used as a title everywhere in the UI. */
    public String getTitle() {
        return trim == null ? "" : trim.getFullName();
    }

    public boolean isAvailable() {
        return status == CarStatus.AVAILABLE;
    }
}
