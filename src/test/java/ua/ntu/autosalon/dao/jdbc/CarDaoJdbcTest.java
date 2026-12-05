package ua.ntu.autosalon.dao.jdbc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** ORDER BY is built from a whitelist: user input can never reach the SQL text. */
class CarDaoJdbcTest {
    @Test
    void knownSortsAreMapped() {
        assertEquals("c.price ASC, c.id", CarDaoJdbc.orderBy("price_asc"));
        assertEquals("c.price DESC, c.id", CarDaoJdbc.orderBy("price_desc"));
        assertEquals("c.production_year DESC, c.id", CarDaoJdbc.orderBy("year_desc"));
    }

    @Test
    void unknownOrMaliciousSortFallsBackToDefault() {
        String def = CarDaoJdbc.orderBy("newest");
        assertEquals(def, CarDaoJdbc.orderBy(null));
        assertEquals(def, CarDaoJdbc.orderBy("price; DROP TABLE car"));
        assertEquals(def, CarDaoJdbc.orderBy("1 OR 1=1"));
    }
}
