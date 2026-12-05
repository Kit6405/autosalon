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
import ua.ntu.autosalon.dao.DealDao;
import ua.ntu.autosalon.dao.RequestDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Tx;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DealServiceTest {
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneId.of("Europe/Kiev"));
    static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    @Mock DealDao deals;
    @Mock RequestDao requests;
    @Mock CarDao cars;
    @Mock DataSource ds;
    @Mock Connection conn;
    DealService service;

    final User client = TestData.user(3, Role.CLIENT);
    final User manager = TestData.user(2, Role.MANAGER);

    @BeforeEach
    void setUp() throws Exception {
        when(ds.getConnection()).thenReturn(conn);
        service = new DealService(deals, requests, cars, new Tx(ds), CLOCK);
    }

    private CarRequest approvedPurchase() {
        return TestData.request(5, client, TestData.car(1, CarStatus.RESERVED),
                RequestType.PURCHASE, RequestStatus.APPROVED, manager);
    }

    @Test
    void dealMarksCarSoldCompletesRequestAndRejectsOthers() throws Exception {
        CarRequest r = approvedPurchase();
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        when(cars.findByIdForUpdate(any(Connection.class), eq(1L)))
                .thenReturn(Optional.of(TestData.car(1, CarStatus.RESERVED)));
        when(deals.insert(any(Connection.class), any(Deal.class))).thenReturn(77L);

        long id = service.create(manager, 5L, new BigDecimal("31000"), PaymentMethod.CARD, TODAY, " ok ");

        assertEquals(77L, id);
        verify(cars).updateStatus(any(Connection.class), eq(1L), eq(CarStatus.SOLD));
        verify(requests).updateProcessing(any(Connection.class), eq(5L), eq(RequestStatus.COMPLETED), isNull(), anyString());
        verify(requests).rejectOtherOpenRequests(any(Connection.class), eq(1L), eq(5L), anyString());
        verify(conn).commit();
        verify(conn, never()).rollback();
    }

    @Test
    void dealRequiresApprovedPurchaseRequest() throws Exception {
        CarRequest r = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.IN_PROGRESS, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        assertThrows(BusinessRuleException.class,
                () -> service.create(manager, 5L, new BigDecimal("31000"), PaymentMethod.CASH, TODAY, null));
        verify(deals, never()).insert(any(), any());
        verify(conn).rollback();
    }

    @Test
    void dealRequiresReservedCar() {
        CarRequest r = approvedPurchase();
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        when(cars.findByIdForUpdate(any(Connection.class), eq(1L)))
                .thenReturn(Optional.of(TestData.car(1, CarStatus.SOLD)));
        assertThrows(BusinessRuleException.class,
                () -> service.create(manager, 5L, new BigDecimal("31000"), PaymentMethod.CASH, TODAY, null));
        verify(deals, never()).insert(any(), any());
    }

    @Test
    void invalidInputIsRejectedBeforeAnyDatabaseWork() {
        assertThrows(ValidationException.class,
                () -> service.create(manager, 5L, new BigDecimal("-1"), PaymentMethod.CASH, TODAY, null));
        assertThrows(ValidationException.class,
                () -> service.create(manager, 5L, new BigDecimal("1000"), null, TODAY, null));
        assertThrows(ValidationException.class,
                () -> service.create(manager, 5L, new BigDecimal("1000"), PaymentMethod.CASH, TODAY.plusDays(1), null));
        verifyNoInteractions(requests, cars, deals);
    }

    @Test
    void clientCannotRegisterDeals() {
        assertThrows(AccessDeniedException.class,
                () -> service.create(client, 5L, new BigDecimal("1000"), PaymentMethod.CASH, TODAY, null));
    }

    @Test
    void anotherManagerCannotCloseTheDeal() {
        User other = TestData.user(8, Role.MANAGER);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(approvedPurchase()));
        assertThrows(AccessDeniedException.class,
                () -> service.create(other, 5L, new BigDecimal("1000"), PaymentMethod.CASH, TODAY, null));
    }
}
