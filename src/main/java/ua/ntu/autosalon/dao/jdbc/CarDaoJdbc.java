package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.CarDao;
import ua.ntu.autosalon.model.Car;
import ua.ntu.autosalon.model.CarFilter;
import ua.ntu.autosalon.model.CarStatus;
import ua.ntu.autosalon.model.Page;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarDaoJdbc implements CarDao {
    private final DataSource ds;

    public CarDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public Page<Car> search(CarFilter f) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (f.getQ() != null) {
            where.append(" AND (CONCAT_WS(' ', b.name, m.name, t.name) LIKE ? OR c.vin LIKE ?)");
            String like = "%" + Jdbc.escapeLike(f.getQ()) + "%";
            params.add(like);
            params.add(like);
        }
        if (f.getBrandId() != null) {
            where.append(" AND b.id = ?");
            params.add(f.getBrandId());
        }
        if (f.getPriceFrom() != null) {
            where.append(" AND c.price >= ?");
            params.add(f.getPriceFrom());
        }
        if (f.getPriceTo() != null) {
            where.append(" AND c.price <= ?");
            params.add(f.getPriceTo());
        }
        if (f.getYearFrom() != null) {
            where.append(" AND c.production_year >= ?");
            params.add(f.getYearFrom());
        }
        if (f.getYearTo() != null) {
            where.append(" AND c.production_year <= ?");
            params.add(f.getYearTo());
        }
        if (f.getFuelType() != null) {
            where.append(" AND t.fuel_type = ?");
            params.add(f.getFuelType());
        }
        if (f.getTransmission() != null) {
            where.append(" AND t.transmission = ?");
            params.add(f.getTransmission());
        }
        if (f.getBodyType() != null) {
            where.append(" AND m.body_type = ?");
            params.add(f.getBodyType());
        }
        if (f.getStatus() != null) {
            where.append(" AND c.status = ?");
            params.add(f.getStatus());
        }

        long total = Jdbc.queryOne(ds, "SELECT COUNT(*)" + CarSql.FROM + where,
                rs -> rs.getLong(1), params.toArray()).orElse(0L);

        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add(f.getPageSize());
        pageParams.add(f.getOffset());
        List<Car> items = Jdbc.query(ds,
                CarSql.SELECT + where + " ORDER BY " + orderBy(f.getSort()) + " LIMIT ? OFFSET ?",
                CarSql::mapCar, pageParams.toArray());
        return new Page<>(items, f.getPage(), f.getPageSize(), total);
    }

    /** ORDER BY is chosen from a fixed whitelist, user input is never concatenated into SQL. */
    static String orderBy(String sort) {
        return switch (sort == null ? "" : sort) {
            case "price_asc" -> "c.price ASC, c.id";
            case "price_desc" -> "c.price DESC, c.id";
            case "year_desc" -> "c.production_year DESC, c.id";
            case "year_asc" -> "c.production_year ASC, c.id";
            default -> "c.created_at DESC, c.id DESC";
        };
    }

    @Override
    public Optional<Car> findById(long id) {
        return Jdbc.queryOne(ds, CarSql.SELECT + " WHERE c.id = ?", CarSql::mapCar, id);
    }

    @Override
    public List<Car> findLatestAvailable(int limit) {
        return Jdbc.query(ds,
                CarSql.SELECT + " WHERE c.status = 'AVAILABLE' ORDER BY c.created_at DESC, c.id DESC LIMIT ?",
                CarSql::mapCar, limit);
    }

    @Override
    public long insert(Car c) {
        return Jdbc.insert(ds,
                "INSERT INTO car (trim_id, vin, production_year, color, mileage, price, status, image_url, description) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                c.getTrim().getId(), c.getVin(), c.getProductionYear(), c.getColor(), c.getMileage(),
                c.getPrice(), c.getStatus(), c.getImageUrl(), c.getDescription());
    }

    @Override
    public void update(Car c) {
        Jdbc.update(ds,
                "UPDATE car SET trim_id = ?, vin = ?, production_year = ?, color = ?, mileage = ?, price = ?, "
              + "status = ?, image_url = ?, description = ? WHERE id = ?",
                c.getTrim().getId(), c.getVin(), c.getProductionYear(), c.getColor(), c.getMileage(),
                c.getPrice(), c.getStatus(), c.getImageUrl(), c.getDescription(), c.getId());
    }

    @Override
    public void delete(long id) {
        Jdbc.update(ds, "DELETE FROM car WHERE id = ?", id);
    }

    @Override
    public boolean vinExists(String vin, long excludeId) {
        return Jdbc.queryOne(ds, "SELECT COUNT(*) FROM car WHERE vin = ? AND id <> ?",
                rs -> rs.getLong(1), vin, excludeId).orElse(0L) > 0;
    }

    @Override
    public Optional<Car> findByIdForUpdate(Connection c, long id) {
        // FOR UPDATE cannot be combined with joins on other tables' rows only; OF c limits the lock to car
        return Jdbc.queryOne(c, CarSql.SELECT + " WHERE c.id = ? FOR UPDATE OF c", CarSql::mapCar, id);
    }

    @Override
    public void updateStatus(Connection c, long id, CarStatus status) {
        Jdbc.update(c, "UPDATE car SET status = ? WHERE id = ?", status, id);
    }
}
