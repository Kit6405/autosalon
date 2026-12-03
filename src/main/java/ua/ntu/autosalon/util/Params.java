package ua.ntu.autosalon.util;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;

/** Lenient parsing of request parameters: an unparsable value yields null instead of an exception. */
public final class Params {
    private Params() {
    }

    /** Trimmed parameter value, never null. */
    public static String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public static Long parseLong(String s) {
        try {
            return blankToNull(s) == null ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseInt(String s) {
        try {
            return blankToNull(s) == null ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Accepts both "12.5" and "12,5". */
    public static BigDecimal parseDecimal(String s) {
        try {
            return blankToNull(s) == null ? null : new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static <E extends Enum<E>> E parseEnum(Class<E> type, String s) {
        try {
            return blankToNull(s) == null ? null : Enum.valueOf(type, s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
