package ua.ntu.autosalon.dao;

import ua.ntu.autosalon.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    long insert(User user);

    /** Updates name, phone, role and enabled flag (not the e-mail and not the password). */
    void update(User user);

    void updatePassword(long id, String passwordHash);
}
