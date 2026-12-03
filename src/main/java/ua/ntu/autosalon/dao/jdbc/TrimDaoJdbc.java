package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.TrimDao;
import ua.ntu.autosalon.model.Trim;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class TrimDaoJdbc implements TrimDao {
    private static final String SELECT =
            "SELECT t.id AS t_id, t.name AS t_name, t.engine_volume AS t_engine, t.power_hp AS t_power, "
          + "t.fuel_type AS t_fuel, t.transmission AS t_trans, t.drive_type AS t_drive, "
          + "t.equipment AS t_equipment, m.id AS m_id, m.name AS m_name, m.body_type AS m_body, "
          + "b.id AS b_id, b.name AS b_name, b.country AS b_country "
          + "FROM trim_level t JOIN car_model m ON m.id = t.model_id JOIN brand b ON b.id = m.brand_id";

    private final DataSource ds;

    public TrimDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<Trim> findAll() {
        return Jdbc.query(ds, SELECT + " ORDER BY b.name, m.name, t.name", CarSql::mapTrim);
    }

    @Override
    public Optional<Trim> findById(long id) {
        return Jdbc.queryOne(ds, SELECT + " WHERE t.id = ?", CarSql::mapTrim, id);
    }

    @Override
    public long insert(Trim t) {
        return Jdbc.insert(ds,
                "INSERT INTO trim_level (model_id, name, engine_volume, power_hp, fuel_type, transmission, "
              + "drive_type, equipment) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                t.getModel().getId(), t.getName(), t.getEngineVolume(), t.getPowerHp(), t.getFuelType(),
                t.getTransmission(), t.getDriveType(), t.getEquipment());
    }

    @Override
    public void update(Trim t) {
        Jdbc.update(ds,
                "UPDATE trim_level SET model_id = ?, name = ?, engine_volume = ?, power_hp = ?, fuel_type = ?, "
              + "transmission = ?, drive_type = ?, equipment = ? WHERE id = ?",
                t.getModel().getId(), t.getName(), t.getEngineVolume(), t.getPowerHp(), t.getFuelType(),
                t.getTransmission(), t.getDriveType(), t.getEquipment(), t.getId());
    }

    @Override
    public void delete(long id) {
        Jdbc.update(ds, "DELETE FROM trim_level WHERE id = ?", id);
    }
}
