package academy.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class DateUtils {
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private static final DateTimeFormatter NGINX_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public static LocalDateTime parseIsoDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }

        try {
            return LocalDateTime.parse(dateString, ISO_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid ISO8601 date format: " + dateString + ". Expected format: YYYY-MM-DDTHH:MM:SS", e);
        }
    }

    public static LocalDateTime parseNginxDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }

        try {
            return LocalDateTime.parse(dateString, NGINX_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid NGINX date format: " + dateString + ". Expected format: dd/MMM/yyyy:HH:mm:ss Z", e);
        }
    }

    public static boolean isInRange(LocalDateTime date, LocalDateTime from, LocalDateTime to) {
        if (date == null) return false;

        boolean afterFrom = (from == null) || !date.isBefore(from);
        boolean beforeTo = (to == null) || !date.isAfter(to);

        return afterFrom && beforeTo;
    }
}
