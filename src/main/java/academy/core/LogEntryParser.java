package academy.core;

import academy.util.DateUtils;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogEntryParser {
    private static final Logger logger = LogManager.getLogger(LogEntryParser.class);

    private static final int GROUP_REMOTE_ADDR = 1;
    private static final int GROUP_REMOTE_USER = 2;
    private static final int GROUP_TIME_LOCAL = 3;
    private static final int GROUP_REQUEST = 4;
    private static final int GROUP_STATUS = 5;
    private static final int GROUP_BODY_BYTES = 6;
    private static final int GROUP_REFERER = 7;
    private static final int GROUP_USER_AGENT = 8;
    private static final String NGINX_LOG_PATTERN =
            "^(\\S+) - (\\S+) \\[([^]]+)\\] \"([^\"]*)\" (\\d{3}) (\\S+) \"([^\"]*)\" \"([^\"]*)\"$";
    private static final Pattern PATTERN = Pattern.compile(NGINX_LOG_PATTERN);

    public LogEntry parse(String logLine) {
        if (logLine == null || logLine.trim().isEmpty()) {
            return null;
        }

        Matcher matcher = PATTERN.matcher(logLine);
        if (!matcher.matches()) {
            logger.warn("Log line doesn't match NGINX format: {}", logLine);
            return null;
        }

        try {
            return buildLogEntry(matcher);
        } catch (Exception e) {
            logger.warn("Failed to parse log line, skipping: {} - {}", logLine, e.getMessage());
            return null;
        }
    }

    private LogEntry buildLogEntry(Matcher matcher) {
        String timeLocalStr = matcher.group(GROUP_TIME_LOCAL);

        LocalDateTime timeLocal = DateUtils.tryParseNginxDate(timeLocalStr).orElseGet(() -> {
            logger.warn("Could not parse NGINX date, trying flexible parser: {}", timeLocalStr);
            return DateUtils.parseFlexibly(timeLocalStr);
        });

        if (timeLocal == null) {
            throw new IllegalArgumentException("Invalid date format: " + timeLocalStr);
        }

        return new LogEntry(
                matcher.group(GROUP_REMOTE_ADDR),
                "-".equals(matcher.group(GROUP_REMOTE_USER)) ? null : matcher.group(GROUP_REMOTE_USER),
                timeLocal,
                matcher.group(GROUP_REQUEST),
                Integer.parseInt(matcher.group(GROUP_STATUS)),
                parseBodyBytesSent(matcher.group(GROUP_BODY_BYTES)),
                "-".equals(matcher.group(GROUP_REFERER)) ? null : matcher.group(GROUP_REFERER),
                "-".equals(matcher.group(GROUP_USER_AGENT)) ? null : matcher.group(GROUP_USER_AGENT));
    }

    private long parseBodyBytesSent(String bytesSentStr) {
        if (bytesSentStr == null || bytesSentStr.isBlank()) {
            return 0L;
        }

        String cleaned = bytesSentStr.trim();
        if ("-".equals(cleaned)) {
            return 0L;
        }
        if (StringUtils.isNumeric(cleaned)) {
            try {
                return Long.parseLong(cleaned);
            } catch (NumberFormatException e) {
                logger.warn("Number too large for long: {}", cleaned);
                return 0L;
            }
        }

        if (NumberUtils.isCreatable(cleaned)) {
            try {
                return NumberUtils.createLong(cleaned);
            } catch (NumberFormatException e) {
                logger.warn("Invalid number format: {}", cleaned);
                return 0L;
            }
        }

        logger.warn("Invalid body bytes value: '{}'", bytesSentStr);
        return 0L;
    }
}
