package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public abstract class TextFormatter {
    protected abstract LoggerWrapper getLogger();

    protected abstract void appendHeader(StringBuilder sb);

    protected abstract void appendGeneralInfo(StringBuilder sb, AnalysisResult result);

    protected abstract void appendResources(StringBuilder sb, AnalysisResult result);

    protected abstract void appendResponseCodes(StringBuilder sb, AnalysisResult result);

    protected abstract void appendSizeStats(StringBuilder sb, AnalysisResult result);

    protected abstract void appendRequestsPerDate(StringBuilder sb, AnalysisResult result);

    protected abstract void appendUniqueProtocols(StringBuilder sb, AnalysisResult result);

    protected abstract void appendFooter(StringBuilder sb);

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

    protected void saveToFile(String content, String outputPath, String formatName) {
        try {
            Path path = Path.of(outputPath);
            Path parentDir = path.getParent();

            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }

            Files.writeString(path, content);
            LoggerWrapper.getLogger(getClass()).debug("{} report saved to: {}", formatName, outputPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save " + formatName + " report", e);
        }
    }

    public String format(AnalysisResult result) {
        getLogger().debug("Formatting as " + getFormatName());
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);
        appendGeneralInfo(sb, result);
        appendResources(sb, result);
        appendResponseCodes(sb, result);
        appendSizeStats(sb, result);
        appendRequestsPerDate(sb, result);
        appendUniqueProtocols(sb, result);
        appendFooter(sb);

        return sb.toString();
    }

    protected abstract String getFormatName();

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
