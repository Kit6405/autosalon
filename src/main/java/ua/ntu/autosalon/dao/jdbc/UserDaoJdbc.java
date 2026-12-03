package ua.ntu.autosalon.dao.jdbc;

import ua.ntu.autosalon.dao.UserDao;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.Jdbc;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDaoJdbc implements UserDao {
    private static final String SELECT =
            "SELECT id, email, password_hash, full_name, phone, role, enabled, created_at FROM users";

    private final DataSource ds;

    public UserDaoJdbc(DataSource ds) {
        this.ds = ds;
    }

    static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setEnabled(rs.getBoolean("enabled"));
        u.setCreatedAt(CarSql.toDate(rs.getTimestamp("created_at")));
        return u;
    }

    @Override
    public Optional<User> findById(long id) {
        return Jdbc.queryOne(ds, SELECT + " WHERE id = ?", UserDaoJdbc::map, id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Jdbc.queryOne(ds, SELECT + " WHERE email = ?", UserDaoJdbc::map, email);
    }

    @Override
    public List<User> findAll() {
        return Jdbc.query(ds, SELECT + " ORDER BY role, full_name", UserDaoJdbc::map);
    }

    @Override
    public long insert(User u) {
        return Jdbc.insert(ds,
                "INSERT INTO users (email, password_hash, full_name, phone, role, enabled) VALUES (?, ?, ?, ?, ?, ?)",
                u.getEmail(), u.getPasswordHash(), u.getFullName(), u.getPhone(), u.getRole(), u.isEnabled());
    }

    @Override
    public void update(User u) {
        Jdbc.update(ds, "UPDATE users SET full_name = ?, phone = ?, role = ?, enabled = ? WHERE id = ?",
                u.getFullName(), u.getPhone(), u.getRole(), u.isEnabled(), u.getId());
    }

    @Override
    public void updatePassword(long id, String passwordHash) {
        Jdbc.update(ds, "UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }
}
