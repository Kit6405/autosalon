package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.Car;
import ua.ntu.autosalon.model.CarFilter;
import ua.ntu.autosalon.model.CarStatus;
import ua.ntu.autosalon.model.Page;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface CarDao {
    Page<Car> search(CarFilter filter);

    Optional<Car> findById(long id);

    List<Car> findLatestAvailable(int limit);

    long insert(Car car);

    void update(Car car);

    void delete(long id);

    boolean vinExists(String vin, long excludeId);

    // ---- operations that take part in a transaction ----------------------------------------------

    /** SELECT ... FOR UPDATE: locks the row until the transaction ends. */
    Optional<Car> findByIdForUpdate(Connection connection, long id);

    void updateStatus(Connection connection, long id, CarStatus status);
}
