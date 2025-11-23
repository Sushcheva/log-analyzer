package academy.output;

import java.util.Locale;

public abstract class TextFormatter {

    protected String formatNumber(long number) {
        return String.format(Locale.US, "%,d", number).replace(",", "_");
    }

    protected String formatNumber(int number) {
        return formatNumber((long) number);
    }

    protected String translateWeekday(String englishWeekday) {
        return switch (englishWeekday.toLowerCase()) {
            case "monday" -> "Понедельник";
            case "tuesday" -> "Вторник";
            case "wednesday" -> "Среда";
            case "thursday" -> "Четверг";
            case "friday" -> "Пятница";
            case "saturday" -> "Суббота";
            case "sunday" -> "Воскресенье";
            default -> englishWeekday;
        };
    }

    protected String getStatusCodeName(int code) {
        return switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "Unknown";
        };
    }
}
