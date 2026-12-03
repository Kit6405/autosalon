package ua.ntu.autosalon.util;

import ua.ntu.autosalon.exception.DaoException;
import ua.ntu.autosalon.exception.DuplicateEntryException;
import ua.ntu.autosalon.exception.ReferenceException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Thin helper over JDBC. Every statement is a {@link PreparedStatement} with bound parameters
 * (protection against SQL injection) and every resource is closed with try-with-resources.
 */
public final class Jdbc {
    private Jdbc() {
    }

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    // ---- variants that take a connection from the pool -----------------------------------------

    public static <T> List<T> query(DataSource ds, String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = ds.getConnection()) {
            return query(c, sql, mapper, params);
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    public static <T> Optional<T> queryOne(DataSource ds, String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = ds.getConnection()) {
            return queryOne(c, sql, mapper, params);
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    public static int update(DataSource ds, String sql, Object... params) {
        try (Connection c = ds.getConnection()) {
            return update(c, sql, params);
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    public static long insert(DataSource ds, String sql, Object... params) {
        try (Connection c = ds.getConnection()) {
            return insert(c, sql, params);
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    // ---- variants that run on a given connection (used inside transactions) ---------------------

    public static <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    public static <T> Optional<T> queryOne(Connection c, String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(c, sql, mapper, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public static int update(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    /** Executes an INSERT and returns the generated AUTO_INCREMENT key. */
    public static long insert(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new DaoException("INSERT did not return a generated key", null);
            }
        } catch (SQLException e) {
            throw translate(sql, e);
        }
    }

    // ---- helpers ---------------------------------------------------------------------------------

    static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object v = params[i];
            int idx = i + 1;
            if (v instanceof Enum<?> e) {
                ps.setString(idx, e.name());
            } else if (v instanceof java.sql.Date d) {
                ps.setDate(idx, d);
            } else if (v instanceof Timestamp t) {
                ps.setTimestamp(idx, t);
            } else if (v instanceof java.util.Date d) {
                ps.setTimestamp(idx, new Timestamp(d.getTime()));
            } else {
                ps.setObject(idx, v);
            }
        }
    }

    /** Maps vendor error codes of constraint violations to dedicated exceptions. */
    static DaoException translate(String sql, SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            int code = e.getErrorCode();
            if (code == 1062) {
                return new DuplicateEntryException("Duplicate entry", e);
            }
            if (code == 1451 || code == 1452) {
                return new ReferenceException("Foreign key violation", e);
            }
        }
        return new DaoException("Database error while executing: " + sql, e);
    }

    /** Escapes LIKE wildcards in user input. */
    public static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
