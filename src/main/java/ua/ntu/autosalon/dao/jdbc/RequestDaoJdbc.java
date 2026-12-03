package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.RequestDao;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class RequestDaoJdbc implements RequestDao {
    /** Request + client + (optional) manager + the whole car chain. */
    static final String SELECT =
            "SELECT r.id AS r_id, r.type AS r_type, r.preferred_at AS r_preferred, r.comment AS r_comment, "
          + "r.status AS r_status, r.manager_comment AS r_mgr_comment, r.created_at AS r_created, "
          + "r.updated_at AS r_updated, "
          + "cl.id AS cl_id, cl.full_name AS cl_name, cl.email AS cl_email, cl.phone AS cl_phone, "
          + "mg.id AS mg_id, mg.full_name AS mg_name, mg.email AS mg_email, "
          + CarSql.COLUMNS
          + " FROM car_request r JOIN users cl ON cl.id = r.client_id "
          + "LEFT JOIN users mg ON mg.id = r.manager_id "
          + "JOIN car c ON c.id = r.car_id JOIN trim_level t ON t.id = c.trim_id "
          + "JOIN car_model m ON m.id = t.model_id JOIN brand b ON b.id = m.brand_id";

    private final DataSource ds;

    public RequestDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    static CarRequest map(ResultSet rs) throws SQLException {
        CarRequest r = new CarRequest();
        r.setId(rs.getLong("r_id"));
        r.setType(RequestType.valueOf(rs.getString("r_type")));
        r.setPreferredAt(CarSql.toDate(rs.getTimestamp("r_preferred")));
        r.setComment(rs.getString("r_comment"));
        r.setStatus(RequestStatus.valueOf(rs.getString("r_status")));
        r.setManagerComment(rs.getString("r_mgr_comment"));
        r.setCreatedAt(CarSql.toDate(rs.getTimestamp("r_created")));
        r.setUpdatedAt(CarSql.toDate(rs.getTimestamp("r_updated")));

        User client = new User();
        client.setId(rs.getLong("cl_id"));
        client.setFullName(rs.getString("cl_name"));
        client.setEmail(rs.getString("cl_email"));
        client.setPhone(rs.getString("cl_phone"));
        r.setClient(client);

        Long managerId = CarSql.getLongOrNull(rs, "mg_id");
        if (managerId != null) {
            User manager = new User();
            manager.setId(managerId);
            manager.setFullName(rs.getString("mg_name"));
            manager.setEmail(rs.getString("mg_email"));
            r.setManager(manager);
        }
        r.setCar(CarSql.mapCar(rs));
        return r;
    }

    @Override
    public long insert(CarRequest r) {
        return Jdbc.insert(ds,
                "INSERT INTO car_request (client_id, car_id, type, preferred_at, comment, status) "
              + "VALUES (?, ?, ?, ?, ?, ?)",
                r.getClient().getId(), r.getCar().getId(), r.getType(), r.getPreferredAt(),
                r.getComment(), RequestStatus.NEW);
    }

    @Override
    public Optional<CarRequest> findById(long id) {
        return Jdbc.queryOne(ds, SELECT + " WHERE r.id = ?", RequestDaoJdbc::map, id);
    }

    @Override
    public List<CarRequest> findByClient(long clientId) {
        return Jdbc.query(ds, SELECT + " WHERE r.client_id = ? ORDER BY r.created_at DESC, r.id DESC",
                RequestDaoJdbc::map, clientId);
    }

    @Override
    public List<CarRequest> search(RequestStatus status, RequestType type) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (status != null) {
            sql.append(" AND r.status = ?");
            params.add(status);
        }
        if (type != null) {
            sql.append(" AND r.type = ?");
            params.add(type);
        }
        sql.append(" ORDER BY FIELD(r.status, 'NEW', 'IN_PROGRESS', 'APPROVED', 'COMPLETED', 'REJECTED', 'CANCELLED'),"
                + " r.created_at DESC, r.id DESC");
        return Jdbc.query(ds, sql.toString(), RequestDaoJdbc::map, params.toArray());
    }

    @Override
    public boolean hasActiveRequest(long clientId, long carId, RequestType type) {
        return Jdbc.queryOne(ds,
                "SELECT COUNT(*) FROM car_request WHERE client_id = ? AND car_id = ? AND type = ? "
              + "AND status IN ('NEW', 'IN_PROGRESS', 'APPROVED')",
                rs -> rs.getLong(1), clientId, carId, type).orElse(0L) > 0;
    }

    @Override
    public int countTestDrivesBetween(long carId, Date after, Date before) {
        return Jdbc.queryOne(ds,
                "SELECT COUNT(*) FROM car_request WHERE car_id = ? AND type = 'TEST_DRIVE' "
              + "AND status IN ('NEW', 'IN_PROGRESS', 'APPROVED') AND preferred_at > ? AND preferred_at < ?",
                rs -> rs.getInt(1), carId, after, before).orElse(0);
    }

    @Override
    public Optional<CarRequest> findByIdForUpdate(Connection c, long id) {
        return Jdbc.queryOne(c, SELECT + " WHERE r.id = ? FOR UPDATE OF r", RequestDaoJdbc::map, id);
    }

    @Override
    public void updateProcessing(Connection c, long id, RequestStatus status, Long managerId, String comment) {
        Jdbc.update(c,
                "UPDATE car_request SET status = ?, manager_id = COALESCE(?, manager_id), "
              + "manager_comment = COALESCE(?, manager_comment) WHERE id = ?",
                status, managerId, comment, id);
    }

    @Override
    public int rejectOtherOpenRequests(Connection c, long carId, long exceptRequestId, String comment) {
        return Jdbc.update(c,
                "UPDATE car_request SET status = 'REJECTED', manager_comment = ? "
              + "WHERE car_id = ? AND id <> ? AND status IN ('NEW', 'IN_PROGRESS', 'APPROVED')",
                comment, carId, exceptRequestId);
    }
}
