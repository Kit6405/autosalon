package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.DealDao;
import ua.ntu.autosalon.model.Deal;
import ua.ntu.autosalon.model.PaymentMethod;
import ua.ntu.autosalon.model.SalesRow;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class DealDaoJdbc implements DealDao {
    private static final String SELECT =
            "SELECT d.id AS d_id, d.final_price AS d_price, d.payment_method AS d_payment, "
          + "d.deal_date AS d_date, d.note AS d_note, d.created_at AS d_created, "
          + RequestDaoJdbc.SELECT.substring("SELECT ".length())
          + " JOIN deal d ON d.request_id = r.id";

    /** Common FROM part of the aggregate queries. */
    private static final String AGG_FROM =
            " FROM deal d JOIN car_request r ON r.id = d.request_id JOIN users mg ON mg.id = r.manager_id "
          + "JOIN car c ON c.id = r.car_id JOIN trim_level t ON t.id = c.trim_id "
          + "JOIN car_model m ON m.id = t.model_id JOIN brand b ON b.id = m.brand_id "
          + "WHERE d.deal_date BETWEEN ? AND ?";

    private final DataSource ds;

    public DealDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    private static Deal map(ResultSet rs) throws SQLException {
        Deal d = new Deal();
        d.setId(rs.getLong("d_id"));
        d.setFinalPrice(rs.getBigDecimal("d_price"));
        d.setPaymentMethod(PaymentMethod.valueOf(rs.getString("d_payment")));
        d.setDealDate(rs.getDate("d_date"));
        d.setNote(rs.getString("d_note"));
        d.setCreatedAt(CarSql.toDate(rs.getTimestamp("d_created")));
        d.setRequest(RequestDaoJdbc.map(rs));
        return d;
    }

    @Override
    public long insert(Connection c, Deal d) {
        return Jdbc.insert(c,
                "INSERT INTO deal (request_id, final_price, payment_method, deal_date, note) VALUES (?, ?, ?, ?, ?)",
                d.getRequest().getId(), d.getFinalPrice(), d.getPaymentMethod(), d.getDealDate(), d.getNote());
    }

    @Override
    public Optional<Deal> findById(long id) {
        return Jdbc.queryOne(ds, SELECT + " WHERE d.id = ?", DealDaoJdbc::map, id);
    }

    @Override
    public Optional<Deal> findByRequestId(long requestId) {
        return Jdbc.queryOne(ds, SELECT + " WHERE d.request_id = ?", DealDaoJdbc::map, requestId);
    }

    @Override
    public List<Deal> findBetween(Date from, Date to) {
        return Jdbc.query(ds, SELECT + " WHERE d.deal_date BETWEEN ? AND ? ORDER BY d.deal_date DESC, d.id DESC",
                DealDaoJdbc::map, from, to);
    }

    @Override
    public SalesRow totals(Date from, Date to) {
        return Jdbc.queryOne(ds,
                "SELECT COUNT(*) AS cnt, COALESCE(SUM(d.final_price), 0) AS total FROM deal d "
              + "WHERE d.deal_date BETWEEN ? AND ?",
                rs -> new SalesRow("Усього", rs.getLong("cnt"), rs.getBigDecimal("total")), from, to)
                .orElse(new SalesRow("Усього", 0, BigDecimal.ZERO));
    }

    @Override
    public List<SalesRow> salesByBrand(Date from, Date to) {
        return Jdbc.query(ds,
                "SELECT b.name AS label, COUNT(*) AS cnt, SUM(d.final_price) AS total" + AGG_FROM
              + " GROUP BY b.id, b.name ORDER BY total DESC",
                rs -> new SalesRow(rs.getString("label"), rs.getLong("cnt"), rs.getBigDecimal("total")), from, to);
    }

    @Override
    public List<SalesRow> salesByManager(Date from, Date to) {
        return Jdbc.query(ds,
                "SELECT mg.full_name AS label, COUNT(*) AS cnt, SUM(d.final_price) AS total" + AGG_FROM
              + " GROUP BY mg.id, mg.full_name ORDER BY total DESC",
                rs -> new SalesRow(rs.getString("label"), rs.getLong("cnt"), rs.getBigDecimal("total")), from, to);
    }
}
