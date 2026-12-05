package ua.ntu.autosalon.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CarFilterTest {
    private static CarFilter parse(Map<String, String> params) {
        return CarFilter.parse(params::get);
    }

    @Test
    void validParametersAreParsed() {
        Map<String, String> p = new HashMap<>();
        p.put("q", "  camry ");
        p.put("brandId", "3");
        p.put("priceFrom", "20000,50");
        p.put("yearFrom", "2022");
        p.put("fuelType", "HYBRID");
        p.put("sort", "price_desc");
        p.put("page", "4");
        CarFilter f = parse(p);
        assertEquals("camry", f.getQ());
        assertEquals(3L, f.getBrandId());
        assertEquals(new BigDecimal("20000.50"), f.getPriceFrom());
        assertEquals(2022, f.getYearFrom());
        assertEquals(FuelType.HYBRID, f.getFuelType());
        assertEquals("price_desc", f.getSort());
        assertEquals(4, f.getPage());
        assertEquals(3 * f.getPageSize(), f.getOffset());
    }

    @Test
    void garbageIsIgnoredInsteadOfFailing() {
        Map<String, String> p = new HashMap<>();
        p.put("brandId", "abc");
        p.put("priceTo", "-");
        p.put("fuelType", "ROCKET");
        p.put("page", "-5");
        p.put("sort", "price_asc; DROP TABLE car");
        CarFilter f = parse(p);
        assertNull(f.getBrandId());
        assertNull(f.getPriceTo());
        assertNull(f.getFuelType());
        assertEquals(1, f.getPage());
        assertEquals("newest", f.getSort());
    }

    @Test
    void emptyRequestGivesDefaults() {
        CarFilter f = parse(new HashMap<>());
        assertNull(f.getQ());
        assertEquals(1, f.getPage());
        assertEquals(0, f.getOffset());
        assertEquals("newest", f.getSort());
    }

    @Test
    void pageCountIsRoundedUp() {
        Page<String> p = new Page<>(java.util.List.of(), 1, 9, 19);
        assertEquals(3, p.getTotalPages());
        assertEquals(1, new Page<String>(java.util.List.of(), 1, 9, 0).getTotalPages());
    }
}
