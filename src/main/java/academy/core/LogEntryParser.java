package academy.core;

import academy.util.DateUtils;
import academy.util.LoggerWrapper;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogEntryParser {
    private static final LoggerWrapper logger = LoggerWrapper.getLogger(LogEntryParser.class);

    private static final String NGINX_LOG_PATTERN =
            "^(\\S+) - (\\S+) \\[(.+?)\\] \"(.+?)\" (\\d{3}) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$";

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
            logger.warn("Failed to parse log line: {} - {}", logLine, e.getMessage());
            return null;
        }
    }

    private LogEntry buildLogEntry(Matcher matcher) {
        String remoteAddr = matcher.group(1);
        String remoteUser = "-".equals(matcher.group(2)) ? null : matcher.group(2);
        LocalDateTime timeLocal = parseNginxTime(matcher.group(3));
        String request = matcher.group(4);
        int status = Integer.parseInt(matcher.group(5));
        String bytesSentStr = matcher.group(6);
        long bodyBytesSent;
        if ("-".equals(bytesSentStr)) {
            bodyBytesSent = 0L;
        } else {
            try {
                bodyBytesSent = Long.parseLong(bytesSentStr);
            } catch (NumberFormatException e) {
                logger.warn("Invalid bodyBytesSent value: {}", bytesSentStr);
                bodyBytesSent = 0L;
            }
        }
        String httpReferer = "-".equals(matcher.group(7)) ? null : matcher.group(7);
        String httpUserAgent = "-".equals(matcher.group(8)) ? null : matcher.group(8);

        return new LogEntry(
                remoteAddr, remoteUser, timeLocal, request, status, bodyBytesSent, httpReferer, httpUserAgent);
    }

    private LocalDateTime parseNginxTime(String timeString) {
        try {
            return DateUtils.parseNginxDate(timeString);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid NGINX time format: " + timeString, e);
        }
    }
}
