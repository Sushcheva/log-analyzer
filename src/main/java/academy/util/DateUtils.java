package academy.util;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;

public class DateUtils {

    private static final DateTimeFormatter[] ISO_FORMATTERS = {
        DateTimeFormatter.ISO_ZONED_DATE_TIME,
        DateTimeFormatter.ISO_OFFSET_DATE_TIME,
        DateTimeFormatter.ISO_INSTANT,
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .append(DateTimeFormatter.ISO_LOCAL_DATE)
                .appendLiteral(' ')
                .append(DateTimeFormatter.ISO_LOCAL_TIME)
                .toFormatter(),
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .append(DateTimeFormatter.ISO_LOCAL_DATE)
                .appendLiteral('T')
                .appendPattern("HH:mm")
                .toFormatter(),
        new DateTimeFormatterBuilder().append(DateTimeFormatter.ISO_LOCAL_DATE).toFormatter() // 2025-03-01
    };

    private static final DateTimeFormatter[] NGINX_FORMATTERS = {
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern("d/MMM/yyyy:HH:mm:ss")
                .optionalStart()
                .appendPattern(" Z")
                .optionalEnd()
                .toFormatter(Locale.ENGLISH),
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern("d/MMM/yyyy:HH:mm:ss")
                .toFormatter(Locale.ENGLISH),
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern("d/MMM:HH:mm:ss")
                .optionalStart()
                .appendPattern(" Z")
                .optionalEnd()
                .parseDefaulting(
                        java.time.temporal.ChronoField.YEAR,
                        java.time.Year.now().getValue())
                .toFormatter(Locale.ENGLISH),
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern("d.MMM.yyyy:HH:mm:ss")
                .optionalStart()
                .appendPattern(" Z")
                .optionalEnd()
                .toFormatter(Locale.ENGLISH),
        new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern("EEE MMM d HH:mm:ss yyyy")
                .toFormatter(Locale.ENGLISH)
    };

    public static LocalDateTime parseIsoDate(String dateString) {
        return parseDate(dateString, ISO_FORMATTERS, "ISO8601")
                .orElseThrow(() -> new IllegalArgumentException(String.format(
                        "Invalid ISO8601 date format: '%s'. " + "Expected formats: YYYY-MM-DDTHH:MM:SS[Z], "
                                + "YYYY-MM-DDTHH:MM:SS±HH:MM, YYYY-MM-DDTHH:MM:SS",
                        dateString)));
    }

    private static Optional<LocalDateTime> parseDate(
            String dateString, DateTimeFormatter[] formatters, String formatName) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return Optional.empty();
        }

        String trimmed = dateString.trim();

        if ("NGINX".equals(formatName)) {
            trimmed = trimmed.replaceAll("[\\[\\]]", "");
        }

        for (DateTimeFormatter formatter : formatters) {
            Optional<LocalDateTime> result = tryParseWithFormatter(trimmed, formatter);
            if (result.isPresent()) {
                return result;
            }
        }

        return Optional.empty();
    }

    private static Optional<LocalDateTime> tryParseWithFormatter(String dateString, DateTimeFormatter formatter) {
        try {
            if (dateString.matches(".*[Zz]|.*[+-]\\d{2}:?\\d{2}")) {
                try {
                    ZonedDateTime zoned = ZonedDateTime.parse(dateString, formatter);
                    return Optional.of(zoned.toLocalDateTime());
                } catch (DateTimeParseException ignored) {

                }
            }

            return Optional.of(LocalDateTime.parse(dateString, formatter));

        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public static Optional<LocalDateTime> tryParseIsoDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return Optional.empty();
        }
        return parseDate(dateString.trim(), ISO_FORMATTERS, "ISO8601");
    }

    public static Optional<LocalDateTime> tryParseNginxDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return Optional.empty();
        }
        String cleaned = dateString.trim().replaceAll("[\\[\\]]", "");
        return parseDate(cleaned, NGINX_FORMATTERS, "NGINX");
    }

    public static boolean isInRange(LocalDateTime date, LocalDateTime from, LocalDateTime to) {
        if (date == null) {
            return false;
        }

        boolean afterFrom = (from == null) || !date.isBefore(from);
        boolean beforeTo = (to == null) || !date.isAfter(to);

        return afterFrom && beforeTo;
    }

    public static String formatForDisplay(LocalDateTime date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public static LocalDateTime parseFlexibly(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }

        String trimmed = dateString.trim();

        Optional<LocalDateTime> isoResult = tryParseIsoDate(trimmed);
        if (isoResult.isPresent()) {
            return isoResult.orElseThrow();
        }

        Optional<LocalDateTime> nginxResult = tryParseNginxDate(trimmed);
        if (nginxResult.isPresent()) {
            return nginxResult.orElseThrow();
        }

        return tryCommonFormats(trimmed).orElse(null);
    }

    private static Optional<LocalDateTime> tryCommonFormats(String dateString) {
        DateTimeFormatter[] commonFormatters = {
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss yyyy", Locale.ENGLISH)
        };

        for (DateTimeFormatter formatter : commonFormatters) {
            try {
                return Optional.of(LocalDateTime.parse(dateString, formatter));
            } catch (DateTimeParseException ignored) {

            }
        }

        return Optional.empty();
    }

    public static void validateDateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(String.format(
                    "Invalid date range: from (%s) must be before or equal to to (%s)",
                    formatForDisplay(from), formatForDisplay(to)));
        }
    }
}
