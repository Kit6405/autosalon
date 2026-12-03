package ua.ntu.autosalon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.dao.UserDao;
import ua.ntu.autosalon.exception.*;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.PasswordHasher;
import ua.ntu.autosalon.util.Validator;

import java.util.List;

/** User administration (admin) and self-service profile changes. */
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserDao users;
    private final PasswordHasher hasher;

    public UserService(UserDao users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public List<User> findAll() {
        return users.findAll();
    }

    public User get(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
    }

    /** Admin creates an account of any role. */
    public User create(String email, String fullName, String phone, Role role, String password) {
        String mail = AuthService.normalizeEmail(email);
        Validator v = new Validator();
        v.check(Validator.isEmail(mail), "email", "Вкажіть коректний e-mail.");
        validateProfile(v, fullName, phone);
        v.check(role != null, "role", "Оберіть роль.");
        v.check(Validator.isStrongPassword(password), "password",
                "Пароль має містити щонайменше 8 символів, літери та цифри.");
        v.throwIfAny();

        User u = new User();
        u.setEmail(mail);
        u.setFullName(fullName.trim());
        u.setPhone(Validator.normalizePhone(phone));
        u.setRole(role);
        u.setEnabled(true);
        u.setPasswordHash(hasher.hash(password));
        try {
            u.setId(users.insert(u));
        } catch (DuplicateEntryException e) {
            throw new ValidationException("email", "Користувач з таким e-mail уже існує.");
        }
        log.info("User created by admin: id={}, role={}", u.getId(), role);
        return u;
    }

    /** Admin edits a user. An administrator cannot demote or block himself. */
    public void update(User actor, long id, String fullName, String phone, Role role,
                       boolean enabled, String newPassword) {
        User u = get(id);
        Validator v = new Validator();
        validateProfile(v, fullName, phone);
        v.check(role != null, "role", "Оберіть роль.");
        if (newPassword != null && !newPassword.isEmpty()) {
            v.check(Validator.isStrongPassword(newPassword), "password",
                    "Пароль має містити щонайменше 8 символів, літери та цифри.");
        }
        v.throwIfAny();
        if (actor.getId().equals(id) && (role != Role.ADMIN || !enabled)) {
            throw new BusinessRuleException("Не можна змінити власну роль або заблокувати власний обліковий запис.");
        }
        u.setFullName(fullName.trim());
        u.setPhone(Validator.normalizePhone(phone));
        u.setRole(role);
        u.setEnabled(enabled);
        users.update(u);
        if (newPassword != null && !newPassword.isEmpty()) {
            users.updatePassword(id, hasher.hash(newPassword));
        }
        log.info("User updated by admin: id={}", id);
    }

    public void setEnabled(User actor, long id, boolean enabled) {
        if (actor.getId().equals(id)) {
            throw new BusinessRuleException("Не можна заблокувати власний обліковий запис.");
        }
        User u = get(id);
        u.setEnabled(enabled);
        users.update(u);
        log.info("User id={} enabled={} (by admin id={})", id, enabled, actor.getId());
    }

    /** The user edits his own name and phone. Returns the updated user. */
    public User updateProfile(long id, String fullName, String phone) {
        Validator v = new Validator();
        validateProfile(v, fullName, phone);
        v.throwIfAny();
        User u = get(id);
        u.setFullName(fullName.trim());
        u.setPhone(Validator.normalizePhone(phone));
        users.update(u);
        u.setPasswordHash(null);
        return u;
    }

    public void changePassword(long id, String current, String newPassword, String confirm) {
        Validator v = new Validator();
        v.required("current", current, "Введіть поточний пароль.");
        v.check(Validator.isStrongPassword(newPassword), "newPassword",
                "Пароль має містити щонайменше 8 символів, літери та цифри.");
        v.check(newPassword != null && newPassword.equals(confirm), "confirm", "Паролі не збігаються.");
        v.throwIfAny();
        User u = get(id);
        if (!hasher.matches(current, u.getPasswordHash())) {
            throw new ValidationException("current", "Поточний пароль введено невірно.");
        }
        users.updatePassword(id, hasher.hash(newPassword));
        log.info("Password changed: user id={}", id);
    }

    private static void validateProfile(Validator v, String fullName, String phone) {
        v.required("fullName", fullName, "Вкажіть ім'я.");
        v.maxLength("fullName", fullName, 100, "Ім'я надто довге (максимум 100 символів).");
        v.check(Validator.isPhone(phone), "phone", "Вкажіть телефон у форматі +380XXXXXXXXX або 0XXXXXXXXX.");
    }
}
