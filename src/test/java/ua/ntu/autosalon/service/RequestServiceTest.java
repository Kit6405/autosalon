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
import ua.ntu.autosalon.dao.RequestDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.*;
import ua.ntu.autosalon.util.Tx;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RequestServiceTest {
    // fixed "now": 2026-12-07 10:00 Europe/Kiev
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneId.of("Europe/Kiev"));

    @Mock RequestDao requests;
    @Mock CarDao cars;
    @Mock DataSource ds;
    @Mock Connection conn;
    RequestService service;

    final User client = TestData.user(3, Role.CLIENT);
    final User manager = TestData.user(2, Role.MANAGER);

    @BeforeEach
    void setUp() throws Exception {
        when(ds.getConnection()).thenReturn(conn);
        service = new RequestService(requests, cars, new Tx(ds), CLOCK);
    }

    private LocalDateTime tomorrowAt(int hour) {
        return LocalDateTime.now(CLOCK).plusDays(1).withHour(hour).withMinute(0).withSecond(0).withNano(0);
    }

    // ---- creating requests -------------------------------------------------------------------

    @Test
    void testDriveCanBeBookedForTomorrowDuringWorkingHours() {
        when(cars.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.AVAILABLE)));
        when(requests.hasActiveRequest(3L, 1L, RequestType.TEST_DRIVE)).thenReturn(false);
        when(requests.countTestDrivesBetween(eq(1L), any(Date.class), any(Date.class))).thenReturn(0);
        when(requests.insert(any(CarRequest.class))).thenReturn(10L);

        CarRequest r = service.create(client, 1L, RequestType.TEST_DRIVE, tomorrowAt(11), "  Привіт ");

        assertEquals(10L, r.getId());
        assertEquals("Привіт", r.getComment());
        assertNotNull(r.getPreferredAt());
        verify(requests).insert(any(CarRequest.class));
    }

    @Test
    void testDriveInThePastIsRejected() {
        LocalDateTime past = LocalDateTime.now(CLOCK).minusHours(3);
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, past, null));
        assertTrue(e.getErrors().containsKey("preferredAt"));
        verify(requests, never()).insert(any());
    }

    @Test
    void testDriveOutsideWorkingHoursIsRejected() {
        assertThrows(ValidationException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, tomorrowAt(20), null));
        assertThrows(ValidationException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, tomorrowAt(7), null));
    }

    @Test
    void testDriveWithoutTimeIsRejected() {
        assertThrows(ValidationException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, null, null));
    }

    @Test
    void testDriveMoreThan30DaysAheadIsRejected() {
        LocalDateTime far = LocalDateTime.now(CLOCK).plusDays(45).withHour(11).withMinute(0);
        assertThrows(ValidationException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, far, null));
    }

    @Test
    void soldCarCannotBeRequested() {
        when(cars.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.SOLD)));
        assertThrows(BusinessRuleException.class,
                () -> service.create(client, 1L, RequestType.PURCHASE, null, null));
    }

    @Test
    void duplicateActiveRequestIsRejected() {
        when(cars.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.AVAILABLE)));
        when(requests.hasActiveRequest(3L, 1L, RequestType.PURCHASE)).thenReturn(true);
        assertThrows(BusinessRuleException.class,
                () -> service.create(client, 1L, RequestType.PURCHASE, null, null));
    }

    @Test
    void occupiedTestDriveSlotIsRejected() {
        when(cars.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.AVAILABLE)));
        when(requests.countTestDrivesBetween(eq(1L), any(Date.class), any(Date.class))).thenReturn(1);
        assertThrows(BusinessRuleException.class,
                () -> service.create(client, 1L, RequestType.TEST_DRIVE, tomorrowAt(12), null));
    }

    @Test
    void onlyClientsCanCreateRequests() {
        assertThrows(AccessDeniedException.class,
                () -> service.create(manager, 1L, RequestType.PURCHASE, null, null));
    }

    @Test
    void purchaseRequestHasNoPreferredTime() {
        when(cars.findById(1L)).thenReturn(Optional.of(TestData.car(1, CarStatus.AVAILABLE)));
        when(requests.insert(any(CarRequest.class))).thenReturn(11L);
        CarRequest r = service.create(client, 1L, RequestType.PURCHASE, tomorrowAt(11), null);
        assertNull(r.getPreferredAt());
    }

    // ---- processing --------------------------------------------------------------------------

    @Test
    void clientCannotCancelSomeoneElsesRequest() {
        CarRequest foreign = TestData.request(5, TestData.user(99, Role.CLIENT),
                TestData.car(1, CarStatus.AVAILABLE), RequestType.PURCHASE, RequestStatus.NEW, null);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(foreign));
        assertThrows(AccessDeniedException.class, () -> service.cancel(client, 5L));
        verify(requests, never()).updateProcessing(any(), anyLong(), any(), any(), any());
    }

    @Test
    void clientCanCancelOwnOpenRequest() {
        CarRequest own = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.NEW, null);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(own));
        service.cancel(client, 5L);
        verify(requests).updateProcessing(any(Connection.class), eq(5L), eq(RequestStatus.CANCELLED), isNull(), isNull());
    }

    @Test
    void clientCannotApprove() {
        CarRequest own = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.NEW, null);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(own));
        assertThrows(AccessDeniedException.class, () -> service.apply(client, 5L, RequestAction.APPROVE, null));
    }

    @Test
    void approvingPurchaseReservesTheCar() throws Exception {
        Car car = TestData.car(1, CarStatus.AVAILABLE);
        CarRequest r = TestData.request(5, client, car, RequestType.PURCHASE, RequestStatus.IN_PROGRESS, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        when(cars.findByIdForUpdate(any(Connection.class), eq(1L))).thenReturn(Optional.of(car));

        service.apply(manager, 5L, RequestAction.APPROVE, null);

        verify(cars).updateStatus(any(Connection.class), eq(1L), eq(CarStatus.RESERVED));
        verify(requests).updateProcessing(any(Connection.class), eq(5L), eq(RequestStatus.APPROVED), isNull(), isNull());
        verify(conn).commit();
    }

    @Test
    void approvingFailsWhenCarIsNoLongerAvailable() throws Exception {
        Car car = TestData.car(1, CarStatus.RESERVED);
        CarRequest r = TestData.request(5, client, car, RequestType.PURCHASE, RequestStatus.IN_PROGRESS, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        when(cars.findByIdForUpdate(any(Connection.class), eq(1L))).thenReturn(Optional.of(car));

        assertThrows(BusinessRuleException.class, () -> service.apply(manager, 5L, RequestAction.APPROVE, null));
        verify(cars, never()).updateStatus(any(), anyLong(), any());
        verify(conn).rollback();
    }

    @Test
    void cancellingApprovedPurchaseReleasesTheReservation() {
        Car car = TestData.car(1, CarStatus.RESERVED);
        CarRequest r = TestData.request(5, client, car, RequestType.PURCHASE, RequestStatus.APPROVED, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));

        service.cancel(client, 5L);

        verify(cars).updateStatus(any(Connection.class), eq(1L), eq(CarStatus.AVAILABLE));
    }

    @Test
    void rejectionRequiresAComment() {
        assertThrows(ValidationException.class, () -> service.apply(manager, 5L, RequestAction.REJECT, "  "));
        verifyNoInteractions(requests);
    }

    @Test
    void forbiddenStatusTransitionIsRefused() {
        CarRequest r = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.NEW, null);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        assertThrows(BusinessRuleException.class, () -> service.apply(manager, 5L, RequestAction.APPROVE, null));
    }

    @Test
    void anotherManagerCannotProcessTheRequest() {
        User other = TestData.user(8, Role.MANAGER);
        CarRequest r = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.IN_PROGRESS, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        assertThrows(AccessDeniedException.class, () -> service.apply(other, 5L, RequestAction.REJECT, "no"));
    }

    @Test
    void purchaseCannotBeCompletedWithoutADeal() {
        CarRequest r = TestData.request(5, client, TestData.car(1, CarStatus.RESERVED),
                RequestType.PURCHASE, RequestStatus.APPROVED, manager);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        assertThrows(BusinessRuleException.class, () -> service.apply(manager, 5L, RequestAction.COMPLETE, null));
    }

    @Test
    void takingARequestAssignsTheManager() {
        CarRequest r = TestData.request(5, client, TestData.car(1, CarStatus.AVAILABLE),
                RequestType.PURCHASE, RequestStatus.NEW, null);
        when(requests.findByIdForUpdate(any(Connection.class), eq(5L))).thenReturn(Optional.of(r));
        service.apply(manager, 5L, RequestAction.TAKE, null);
        verify(requests).updateProcessing(any(Connection.class), eq(5L), eq(RequestStatus.IN_PROGRESS), eq(2L), isNull());
    }
}
