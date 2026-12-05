package ua.ntu.autosalon;

import ua.ntu.autosalon.model.*;

import java.math.BigDecimal;

/** Small factory methods for entities used in unit tests. */
public final class TestData {
    private TestData() {
    }

    public static User user(long id, Role role) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        u.setEmail("user" + id + "@test.ua");
        u.setFullName("User " + id);
        u.setPhone("+380501234567");
        u.setEnabled(true);
        return u;
    }

    public static Car car(long id, CarStatus status) {
        Brand b = new Brand();
        b.setId(1L);
        b.setName("Toyota");
        CarModel m = new CarModel();
        m.setId(1L);
        m.setName("Camry");
        m.setBrand(b);
        m.setBodyType(BodyType.SEDAN);
        Trim t = new Trim();
        t.setId(1L);
        t.setName("Comfort");
        t.setModel(m);
        t.setFuelType(FuelType.PETROL);
        t.setTransmission(Transmission.AUTOMATIC);
        t.setDriveType(DriveType.FWD);
        t.setPowerHp(181);
        t.setEngineVolume(new BigDecimal("2.5"));
        Car c = new Car();
        c.setId(id);
        c.setTrim(t);
        c.setVin("JTNB11HK5P3000101");
        c.setProductionYear(2024);
        c.setColor("Білий");
        c.setPrice(new BigDecimal("32500"));
        c.setStatus(status);
        return c;
    }

    public static CarRequest request(long id, User client, Car car, RequestType type, RequestStatus status,
                                     User manager) {
        CarRequest r = new CarRequest();
        r.setId(id);
        r.setClient(client);
        r.setCar(car);
        r.setType(type);
        r.setStatus(status);
        r.setManager(manager);
        return r;
    }
}
