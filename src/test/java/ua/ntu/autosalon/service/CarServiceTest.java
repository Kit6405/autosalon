package ua.ntu.autosalon.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import ua.ntu.autosalon.TestData;
import ua.ntu.autosalon.dao.CarDao;
import ua.ntu.autosalon.dao.TrimDao;
import ua.ntu.autosalon.exception.BusinessRuleException;
import ua.ntu.autosalon.exception.ReferenceException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CarServiceTest {
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneId.of("Europe/Kiev"));

    @Mock CarDao cars;
    @Mock TrimDao trims;
    CarService service;

    @BeforeEach
    void setUp() {
        service = new CarService(cars, trims, CLOCK);
        when(trims.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.AVAILABLE).getTrim()));
    }

    private Car validNewCar() {
        Car c = TestData.car(1, CarStatus.AVAILABLE);
        c.setId(null);
        c.setVin("JTNB11HK5P3000101");
        c.setProductionYear(2024);
        c.setMileage(0);
        c.setPrice(new BigDecimal("32500"));
        return c;
    }

    @Test
    void validCarIsInserted() {
        when(cars.vinExists("JTNB11HK5P3000101", 0)).thenReturn(false);
        when(cars.insert(any(Car.class))).thenReturn(15L);
        Car saved = service.save(validNewCar(), 1L);
        assertEquals(15L, saved.getId());
    }

    @Test
    void invalidFieldsAreReportedTogether() {
        Car c = validNewCar();
        c.setVin("BAD");
        c.setPrice(new BigDecimal("-5"));
        c.setProductionYear(1980);
        ValidationException e = assertThrows(ValidationException.class, () -> service.save(c, 1L));
        assertTrue(e.getErrors().keySet().containsAll(java.util.List.of("vin", "price", "year")));
        verify(cars, never()).insert(any());
    }

    @Test
    void duplicateVinIsRejected() {
        when(cars.vinExists("JTNB11HK5P3000101", 0)).thenReturn(true);
        ValidationException e = assertThrows(ValidationException.class, () -> service.save(validNewCar(), 1L));
        assertTrue(e.getErrors().containsKey("vin"));
    }

    @Test
    void unsafeImageUrlIsRejected() {
        Car c = validNewCar();
        c.setImageUrl("javascript:alert(1)");
        assertThrows(ValidationException.class, () -> service.save(c, 1L));
    }

    @Test
    void soldStatusCannotBeSetManually() {
        Car existing = TestData.car(1, CarStatus.AVAILABLE);
        when(cars.findById(1L)).thenReturn(Optional.of(existing));
        Car edited = validNewCar();
        edited.setId(1L);
        edited.setStatus(CarStatus.SOLD);
        assertThrows(BusinessRuleException.class, () -> service.save(edited, 1L));
    }

    @Test
    void carWithRequestsCannotBeDeleted() {
        doThrow(new ReferenceException("fk", null)).when(cars).delete(1L);
        assertThrows(BusinessRuleException.class, () -> service.delete(1L));
    }

    @Test
    void publicSearchAlwaysRestrictsToAvailableCars() {
        CarFilter f = new CarFilter();
        f.setStatus(CarStatus.SOLD);
        when(cars.search(f)).thenReturn(new Page<>(java.util.List.of(), 1, 9, 0));
        service.searchPublic(f);
        assertEquals(CarStatus.AVAILABLE, f.getStatus());
    }

    @Test
    void imageUrlWhitelist() {
        assertTrue(CarService.isSafeImageUrl(null));
        assertTrue(CarService.isSafeImageUrl("https://cdn.example.com/a.jpg"));
        assertTrue(CarService.isSafeImageUrl("/img/car.jpg"));
        assertFalse(CarService.isSafeImageUrl("data:text/html;base64,AAAA"));
        assertFalse(CarService.isSafeImageUrl("//evil.example.com/x.png"));
    }
}
