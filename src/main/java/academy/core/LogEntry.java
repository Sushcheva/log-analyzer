package academy.core;

import java.time.LocalDateTime;
import java.util.Objects;

public class LogEntry {
    private final String remoteAddr;
    private final String remoteUser;
    private final LocalDateTime timeLocal;
    private final String request;
    private final int status;
    private final long bodyBytesSent;
    private final String httpReferer;
    private final String httpUserAgent;

    public LogEntry(
            String remoteAddr,
            String remoteUser,
            LocalDateTime timeLocal,
            String request,
            int status,
            long bodyBytesSent,
            String httpReferer,
            String httpUserAgent) {
        this.remoteAddr = remoteAddr;
        this.remoteUser = remoteUser;
        this.timeLocal = timeLocal;
        this.request = request;
        this.status = status;
        this.bodyBytesSent = bodyBytesSent;
        this.httpReferer = httpReferer;
        this.httpUserAgent = httpUserAgent;
    }

    public String getRemoteAddr() {
        return remoteAddr;
    }

    public String getRemoteUser() {
        return remoteUser;
    }

    public LocalDateTime getTimeLocal() {
        return timeLocal;
    }

    public String getRequest() {
        return request;
    }

    public int getStatus() {
        return status;
    }

    public long getBodyBytesSent() {
        return bodyBytesSent;
    }

    public String getHttpReferer() {
        return httpReferer;
    }

    public String getHttpUserAgent() {
        return httpUserAgent;
    }

    public String getResource() {
        if (request == null || request.trim().isEmpty()) {
            return "";
        }

        String[] parts = request.split("\\s+");
        if (parts.length >= 2) {
            return parts[1];
        }
        return request;
    }

    public String getProtocol() {
        if (request == null || request.trim().isEmpty()) {
            return "";
        }

        String[] parts = request.split("\\s+");
        if (parts.length >= 3) {
            return parts[2];
        }
        return "";
    }

    public String getMethod() {
        if (request == null || request.trim().isEmpty()) {
            return "";
        }

        String[] parts = request.split("\\s+");
        if (parts.length >= 1) {
            return parts[0];
        }
        return "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LogEntry logEntry = (LogEntry) o;
        return status == logEntry.status
                && bodyBytesSent == logEntry.bodyBytesSent
                && Objects.equals(remoteAddr, logEntry.remoteAddr)
                && Objects.equals(remoteUser, logEntry.remoteUser)
                && Objects.equals(timeLocal, logEntry.timeLocal)
                && Objects.equals(request, logEntry.request)
                && Objects.equals(httpReferer, logEntry.httpReferer)
                && Objects.equals(httpUserAgent, logEntry.httpUserAgent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                remoteAddr, remoteUser, timeLocal, request, status, bodyBytesSent, httpReferer, httpUserAgent);
    }

    @Override
    public String toString() {
        return String.format(
                "LogEntry{remoteAddr='%s', timeLocal=%s, request='%s', status=%d, bytes=%d}",
                remoteAddr, timeLocal, request, status, bodyBytesSent);
    }
}
