package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.CarModel;

import java.util.List;
import java.util.Optional;

public interface ModelDao {
    List<CarModel> findAll();

    Optional<CarModel> findById(long id);

    long insert(CarModel model);

    void update(CarModel model);

    void delete(long id);
}
