package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.CarRequest;
import ua.ntu.autosalon.model.RequestStatus;
import ua.ntu.autosalon.model.RequestType;

import java.sql.Connection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface RequestDao {
    long insert(CarRequest request);

    Optional<CarRequest> findById(long id);

    List<CarRequest> findByClient(long clientId);

    /** Manager's list; every argument may be null (= no restriction). */
    List<CarRequest> search(RequestStatus status, RequestType type);

    /** True if the client already has a non-closed request of this type for this car. */
    boolean hasActiveRequest(long clientId, long carId, RequestType type);

    /** Number of non-closed test drives of the car whose time lies strictly between the bounds. */
    int countTestDrivesBetween(long carId, Date after, Date before);

    // ---- operations that take part in a transaction ----------------------------------------------

    Optional<CarRequest> findByIdForUpdate(Connection connection, long id);

    /** Sets the new status; manager and comment are changed only when not null. */
    void updateProcessing(Connection connection, long id, RequestStatus status,
                          Long managerId, String managerComment);

    /** Rejects all other open requests (purchase and test drive) of the car after it has been sold. */
    int rejectOtherOpenRequests(Connection connection, long carId, long exceptRequestId, String comment);
}
