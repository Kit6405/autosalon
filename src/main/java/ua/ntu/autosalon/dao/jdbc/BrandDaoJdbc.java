package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.BrandDao;
import ua.ntu.autosalon.model.Brand;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BrandDaoJdbc implements BrandDao {
    private final DataSource ds;

    public BrandDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    private static Brand map(ResultSet rs) throws SQLException {
        Brand b = new Brand();
        b.setId(rs.getLong("id"));
        b.setName(rs.getString("name"));
        b.setCountry(rs.getString("country"));
        return b;
    }

    @Override
    public List<Brand> findAll() {
        return Jdbc.query(ds, "SELECT id, name, country FROM brand ORDER BY name", BrandDaoJdbc::map);
    }

    @Override
    public Optional<Brand> findById(long id) {
        return Jdbc.queryOne(ds, "SELECT id, name, country FROM brand WHERE id = ?", BrandDaoJdbc::map, id);
    }

    @Override
    public long insert(Brand b) {
        return Jdbc.insert(ds, "INSERT INTO brand (name, country) VALUES (?, ?)", b.getName(), b.getCountry());
    }

    @Override
    public void update(Brand b) {
        Jdbc.update(ds, "UPDATE brand SET name = ?, country = ? WHERE id = ?", b.getName(), b.getCountry(), b.getId());
    }

    @Override
    public void delete(long id) {
        Jdbc.update(ds, "DELETE FROM brand WHERE id = ?", id);
    }
}
