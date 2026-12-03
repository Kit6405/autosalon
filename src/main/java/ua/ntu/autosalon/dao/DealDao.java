package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.Deal;
import ua.ntu.autosalon.model.SalesRow;

import java.sql.Connection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface DealDao {
    long insert(Connection connection, Deal deal);

    Optional<Deal> findById(long id);

    Optional<Deal> findByRequestId(long requestId);

    /** Deals with deal_date in [from; to], newest first. */
    List<Deal> findBetween(Date from, Date to);

    /** Number of deals and their total amount in the period (label is not used). */
    SalesRow totals(Date from, Date to);

    List<SalesRow> salesByBrand(Date from, Date to);

    List<SalesRow> salesByManager(Date from, Date to);
}
