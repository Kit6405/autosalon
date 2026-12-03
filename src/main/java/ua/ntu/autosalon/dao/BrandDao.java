package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandDao {
    List<Brand> findAll();

    Optional<Brand> findById(long id);

    long insert(Brand brand);

    void update(Brand brand);

    void delete(long id);
}
