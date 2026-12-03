package ua.ntu.autosalon.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/** Creates the HikariCP connection pool from {@link AppConfig}. */
public final class DataSourceFactory {
    private DataSourceFactory() {
    }

    public static DataSource create() {
        HikariConfig cfg = new HikariConfig();
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setJdbcUrl(AppConfig.get("db.url", "jdbc:mysql://localhost:3306/autosalon"));
        cfg.setUsername(AppConfig.get("db.user", "autosalon"));
        cfg.setPassword(AppConfig.get("db.password", ""));
        cfg.setMaximumPoolSize(AppConfig.getInt("db.pool.size", 10));
        cfg.setPoolName("autosalon-pool");
        return new HikariDataSource(cfg);
    }
}
