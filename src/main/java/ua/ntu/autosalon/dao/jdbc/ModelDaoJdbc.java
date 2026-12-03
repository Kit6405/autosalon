package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.ModelDao;
import ua.ntu.autosalon.model.CarModel;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class ModelDaoJdbc implements ModelDao {
    private static final String SELECT =
            "SELECT m.id AS m_id, m.name AS m_name, m.body_type AS m_body, "
          + "b.id AS b_id, b.name AS b_name, b.country AS b_country "
          + "FROM car_model m JOIN brand b ON b.id = m.brand_id";

    private final DataSource ds;

    public ModelDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public List<CarModel> findAll() {
        return Jdbc.query(ds, SELECT + " ORDER BY b.name, m.name", CarSql::mapModel);
    }

    @Override
    public Optional<CarModel> findById(long id) {
        return Jdbc.queryOne(ds, SELECT + " WHERE m.id = ?", CarSql::mapModel, id);
    }

    @Override
    public long insert(CarModel m) {
        return Jdbc.insert(ds, "INSERT INTO car_model (brand_id, name, body_type) VALUES (?, ?, ?)",
                m.getBrand().getId(), m.getName(), m.getBodyType());
    }

    @Override
    public void update(CarModel m) {
        Jdbc.update(ds, "UPDATE car_model SET brand_id = ?, name = ?, body_type = ? WHERE id = ?",
                m.getBrand().getId(), m.getName(), m.getBodyType(), m.getId());
    }

    @Override
    public void delete(long id) {
        Jdbc.update(ds, "DELETE FROM car_model WHERE id = ?", id);
    }
}
