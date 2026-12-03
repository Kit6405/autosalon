package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.Trim;

import java.util.List;
import java.util.Optional;

public interface TrimDao {
    List<Trim> findAll();

    Optional<Trim> findById(long id);

    long insert(Trim trim);

    void update(Trim trim);

    void delete(long id);
}
