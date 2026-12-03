package ua.ntu.autosalon.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/** BCrypt hashing of passwords (cost factor 12). Plain passwords are never stored or logged. */
public class PasswordHasher {
    private static final int COST = 12;

    public String hash(String plain) {
        return BCrypt.withDefaults().hashToString(COST, plain.toCharArray());
    }

    public boolean matches(String plain, String hash) {
        if (plain == null || hash == null) {
            return false;
        }
        return BCrypt.verifyer().verify(plain.toCharArray(), hash).verified;
    }
}
