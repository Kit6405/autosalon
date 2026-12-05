package ua.ntu.autosalon.service;

import org.junit.jupiter.api.Test;
import ua.ntu.autosalon.dao.DealDao;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.SalesReport;
import ua.ntu.autosalon.model.SalesRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    private final DealDao deals = mock(DealDao.class);
    private final ReportService service = new ReportService(deals);

    @Test
    void averageIsTotalDividedByCount() {
        when(deals.totals(any(), any())).thenReturn(new SalesRow("Усього", 3, new BigDecimal("100000")));
        when(deals.salesByBrand(any(), any())).thenReturn(List.of());
        when(deals.salesByManager(any(), any())).thenReturn(List.of());
        when(deals.findBetween(any(), any())).thenReturn(List.of());

        SalesReport r = service.salesReport(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(3, r.getDealCount());
        assertEquals(new BigDecimal("33333.33"), r.getAverageAmount());
    }

    @Test
    void emptyPeriodGivesZeroAverage() {
        when(deals.totals(any(), any())).thenReturn(new SalesRow("Усього", 0, BigDecimal.ZERO));
        SalesReport r = service.salesReport(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2));
        assertEquals(BigDecimal.ZERO, r.getAverageAmount());
    }

    @Test
    void invalidPeriodsAreRejected() {
        LocalDate d = LocalDate.of(2026, 12, 1);
        assertThrows(ValidationException.class, () -> service.salesReport(null, d));
        assertThrows(ValidationException.class, () -> service.salesReport(d.plusDays(1), d));
        assertThrows(ValidationException.class, () -> service.salesReport(d, d.plusDays(400)));
    }
}
