package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * SQL fragments and row mappers shared by several DAOs. All columns of the car -> trim -> model ->
 * brand chain are aliased with unique labels so that they can be combined with other tables.
 */
final class CarSql {
    private CarSql() {
    }

    static final String COLUMNS =
            "c.id AS c_id, c.vin AS c_vin, c.production_year AS c_year, c.color AS c_color, "
          + "c.mileage AS c_mileage, c.price AS c_price, c.status AS c_status, c.image_url AS c_image, "
          + "c.description AS c_description, c.created_at AS c_created, "
          + "t.id AS t_id, t.name AS t_name, t.engine_volume AS t_engine, t.power_hp AS t_power, "
          + "t.fuel_type AS t_fuel, t.transmission AS t_trans, t.drive_type AS t_drive, "
          + "t.equipment AS t_equipment, "
          + "m.id AS m_id, m.name AS m_name, m.body_type AS m_body, "
          + "b.id AS b_id, b.name AS b_name, b.country AS b_country";

    static final String FROM =
            " FROM car c JOIN trim_level t ON t.id = c.trim_id "
          + "JOIN car_model m ON m.id = t.model_id JOIN brand b ON b.id = m.brand_id";

    static final String SELECT = "SELECT " + COLUMNS + FROM;

    static Brand mapBrand(ResultSet rs) throws SQLException {
        Brand b = new Brand();
        b.setId(rs.getLong("b_id"));
        b.setName(rs.getString("b_name"));
        b.setCountry(rs.getString("b_country"));
        return b;
    }

    static CarModel mapModel(ResultSet rs) throws SQLException {
        CarModel m = new CarModel();
        m.setId(rs.getLong("m_id"));
        m.setName(rs.getString("m_name"));
        m.setBodyType(BodyType.valueOf(rs.getString("m_body")));
        m.setBrand(mapBrand(rs));
        return m;
    }

    static Trim mapTrim(ResultSet rs) throws SQLException {
        Trim t = new Trim();
        t.setId(rs.getLong("t_id"));
        t.setName(rs.getString("t_name"));
        t.setEngineVolume(rs.getBigDecimal("t_engine"));
        t.setPowerHp(rs.getInt("t_power"));
        t.setFuelType(FuelType.valueOf(rs.getString("t_fuel")));
        t.setTransmission(Transmission.valueOf(rs.getString("t_trans")));
        t.setDriveType(DriveType.valueOf(rs.getString("t_drive")));
        t.setEquipment(rs.getString("t_equipment"));
        t.setModel(mapModel(rs));
        return t;
    }

    static Car mapCar(ResultSet rs) throws SQLException {
        Car c = new Car();
        c.setId(rs.getLong("c_id"));
        c.setVin(rs.getString("c_vin"));
        c.setProductionYear(rs.getInt("c_year"));
        c.setColor(rs.getString("c_color"));
        c.setMileage(rs.getInt("c_mileage"));
        c.setPrice(rs.getBigDecimal("c_price"));
        c.setStatus(CarStatus.valueOf(rs.getString("c_status")));
        c.setImageUrl(rs.getString("c_image"));
        c.setDescription(rs.getString("c_description"));
        c.setCreatedAt(toDate(rs.getTimestamp("c_created")));
        c.setTrim(mapTrim(rs));
        return c;
    }

    static Date toDate(Timestamp t) {
        return t == null ? null : new Date(t.getTime());
    }

    /** Nullable BIGINT column. */
    static Long getLongOrNull(ResultSet rs, String label) throws SQLException {
        long v = rs.getLong(label);
        return rs.wasNull() ? null : v;
    }
}
