package ua.ntu.autosalon.model;

import java.math.BigDecimal;

/** Trim level (комплектація) of a model: engine, gearbox, drive and equipment. */
public class Trim {
    private Long id;
    private CarModel model;
    private String name;
    private BigDecimal engineVolume;
    private int powerHp;
    private FuelType fuelType;
    private Transmission transmission;
    private DriveType driveType;
    private String equipment;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CarModel getModel() { return model; }
    public void setModel(CarModel model) { this.model = model; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getEngineVolume() { return engineVolume; }
    public void setEngineVolume(BigDecimal engineVolume) { this.engineVolume = engineVolume; }
    public int getPowerHp() { return powerHp; }
    public void setPowerHp(int powerHp) { this.powerHp = powerHp; }
    public FuelType getFuelType() { return fuelType; }
    public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
    public Transmission getTransmission() { return transmission; }
    public void setTransmission(Transmission transmission) { this.transmission = transmission; }
    public DriveType getDriveType() { return driveType; }
    public void setDriveType(DriveType driveType) { this.driveType = driveType; }
    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public String getFullName() {
        return (model == null ? "" : model.getFullName() + " ") + name;
    }
}
