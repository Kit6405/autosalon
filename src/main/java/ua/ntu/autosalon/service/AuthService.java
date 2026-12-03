package ua.ntu.autosalon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.ntu.autosalon.dao.UserDao;
import ua.ntu.autosalon.exception.AuthenticationException;
import ua.ntu.autosalon.exception.DuplicateEntryException;
import ua.ntu.autosalon.exception.ValidationException;
import ua.ntu.autosalon.model.Role;
import ua.ntu.autosalon.model.User;
import ua.ntu.autosalon.util.PasswordHasher;
import ua.ntu.autosalon.util.Validator;

import java.util.Locale;

/** Registration and login. Passwords are hashed with BCrypt; failures never reveal which part was wrong. */
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    static final String BAD_CREDENTIALS = "Невірний e-mail або пароль.";

    private final UserDao users;
    private final PasswordHasher hasher;
    private volatile String dummyHash;

    public AuthService(UserDao users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    /** Self-registration always creates a CLIENT. */
    public User register(String email, String fullName, String phone, String password, String confirm) {
        String mail = normalizeEmail(email);
        Validator v = new Validator();
        v.check(Validator.isEmail(mail), "email", "Вкажіть коректний e-mail.");
        v.required("fullName", fullName, "Вкажіть ім'я.");
        v.maxLength("fullName", fullName, 100, "Ім'я надто довге (максимум 100 символів).");
        v.check(Validator.isPhone(phone), "phone", "Вкажіть телефон у форматі +380XXXXXXXXX або 0XXXXXXXXX.");
        v.check(Validator.isStrongPassword(password), "password",
                "Пароль має містити щонайменше 8 символів, літери та цифри.");
        v.check(password != null && password.equals(confirm), "confirm", "Паролі не збігаються.");
        v.throwIfAny();

        if (users.findByEmail(mail).isPresent()) {
            throw new ValidationException("email", "Користувач з таким e-mail уже існує.");
        }
        User u = new User();
        u.setEmail(mail);
        u.setFullName(fullName.trim());
        u.setPhone(Validator.normalizePhone(phone));
        u.setPasswordHash(hasher.hash(password));
        u.setRole(Role.CLIENT);
        u.setEnabled(true);
        try {
            u.setId(users.insert(u));
        } catch (DuplicateEntryException e) {
            throw new ValidationException("email", "Користувач з таким e-mail уже існує.");
        }
        log.info("New client registered: id={}", u.getId());
        return u;
    }

    public User login(String email, String password) {
        String mail = normalizeEmail(email);
        User u = mail.isEmpty() || password == null || password.isEmpty()
                ? null : users.findByEmail(mail).orElse(null);
        if (u == null) {
            // spend comparable time as for an existing account (mitigates user enumeration by timing)
            if (password != null) {
                hasher.matches(password, dummyHash());
            }
            log.warn("Failed login: unknown e-mail");
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        if (!hasher.matches(password, u.getPasswordHash())) {
            log.warn("Failed login: wrong password for user id={}", u.getId());
            throw new AuthenticationException(BAD_CREDENTIALS);
        }
        if (!u.isEnabled()) {
            log.warn("Login of blocked user id={}", u.getId());
            throw new AuthenticationException("Обліковий запис заблоковано. Зверніться до адміністратора.");
        }
        u.setPasswordHash(null); // the hash must not stay in the session
        log.info("User logged in: id={}, role={}", u.getId(), u.getRole());
        return u;
    }

    private String dummyHash() {
        if (dummyHash == null) {
            dummyHash = hasher.hash("dummy-password-1");
        }
        return dummyHash;
    }

    static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
