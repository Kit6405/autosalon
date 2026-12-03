package ua.ntu.autosalon.service;

import ua.ntu.autosalon.dao.DealDao;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.SalesReport;
import ua.ntu.autosalon.model.SalesRow;
import ua.ntu.autosalon.util.DateUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/** Sales report for a period. */
public class ReportService {
    static final int MAX_DAYS = 366;

    private final DealDao deals;

    public ReportService(DealDao deals) {
        this.deals = deals;
    }

    public SalesReport salesReport(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ValidationException("from", "Вкажіть початок і кінець періоду.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("from", "Початок періоду не може бути пізніше за кінець.");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_DAYS) {
            throw new ValidationException("to", "Максимальний період звіту — 366 днів.");
        }
        Date f = DateUtil.toSqlDate(from);
        Date t = DateUtil.toSqlDate(to);
        SalesReport r = new SalesReport();
        r.setFrom(f);
        r.setTo(t);
        SalesRow totals = deals.totals(f, t);
        r.setDealCount(totals.getCount());
        r.setTotalAmount(totals.getTotal());
        r.setAverageAmount(totals.getCount() == 0 ? BigDecimal.ZERO
                : totals.getTotal().divide(BigDecimal.valueOf(totals.getCount()), 2, RoundingMode.HALF_UP));
        r.setByBrand(deals.salesByBrand(f, t));
        r.setByManager(deals.salesByManager(f, t));
        r.setDeals(deals.findBetween(f, t));
        return r;
    }
}
