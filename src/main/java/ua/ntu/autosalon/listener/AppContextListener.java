package ua.ntu.autosalon.listener;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.service.Services;
import ua.ntu.autosalon.util.DataSourceFactory;

import javax.sql.DataSource;

/** Creates the connection pool and the services at start-up and releases the pool on shutdown. */
@WebListener
public class AppContextListener implements ServletContextListener {
    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);
    private static final String DS_ATTR = "dataSource";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext ctx = event.getServletContext();
        DataSource ds = DataSourceFactory.create();
        ctx.setAttribute(DS_ATTR, ds);
        ctx.setAttribute(Services.ATTR, new Services(ds));
        log.info("Autosalon application started");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Object ds = event.getServletContext().getAttribute(DS_ATTR);
        if (ds instanceof HikariDataSource hikari) {
            hikari.close();
        }
        log.info("Autosalon application stopped");
    }
}
