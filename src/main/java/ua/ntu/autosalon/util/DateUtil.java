package ua.ntu.autosalon.util;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;

/** Conversions between java.util.Date (used by the model and fmt:formatDate) and java.time. */
public final class DateUtil {
    private static final ZoneId ZONE = ZoneId.of("Europe/Kiev");

    private DateUtil() {
    }

    public static LocalDateTime toLocalDateTime(Date d) {
        return d == null ? null : LocalDateTime.ofInstant(d.toInstant(), ZONE);
    }

    public static Date toDate(LocalDateTime t) {
        return t == null ? null : Timestamp.valueOf(t);
    }

    public static Date toSqlDate(LocalDate d) {
        return d == null ? null : java.sql.Date.valueOf(d);
    }

    public static LocalDate toLocalDate(Date d) {
        if (d == null) {
            return null;
        }
        if (d instanceof java.sql.Date sd) {
            return sd.toLocalDate();
        }
        return d.toInstant().atZone(ZONE).toLocalDate();
    }

    /** Parses the value of &lt;input type="datetime-local"&gt; ("yyyy-MM-ddTHH:mm"); null if invalid. */
    public static LocalDateTime parseDateTimeLocal(String s) {
        try {
            return s == null || s.isBlank() ? null : LocalDateTime.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Parses "yyyy-MM-dd"; null if invalid. */
    public static LocalDate parseDate(String s) {
        try {
            return s == null || s.isBlank() ? null : LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatDateTimeLocal(Date d) {
        LocalDateTime t = toLocalDateTime(d);
        return t == null ? "" : t.withSecond(0).withNano(0).toString();
    }
}
