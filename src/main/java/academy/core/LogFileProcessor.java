package academy.core;

import academy.util.HttpClientManager;
import academy.util.LoggerWrapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class LogFileProcessor {
    private static final LoggerWrapper logger = LoggerWrapper.getLogger(LogFileProcessor.class);
    private final LogEntryParser logEntryParser;

    public LogFileProcessor() {
        this.logEntryParser = new LogEntryParser();
    }

    public List<LogEntry> processFiles(List<String> filePaths) {
        List<LogEntry> allEntries = new ArrayList<>();
        HttpClientManager httpClient = new HttpClientManager();

        try {
            for (String filePath : filePaths) {
                try {
                    logger.info("Processing file: {}", filePath);

                    List<LogEntry> entries = processFile(filePath, httpClient);
                    allEntries.addAll(entries);
                    logger.info("Processed {} entries from {}", entries.size(), filePath);

                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Failed to process file '" + filePath + "': " + e.getMessage(), e);
                } catch (Exception e) {
                    logger.error("Failed to process file {}: {}", filePath, e.getMessage());
                    throw new RuntimeException("Failed to process file: " + filePath, e);
                }
            }
        } finally {
            httpClient.close();
        }

        if (allEntries.isEmpty()) {
            logger.warn("No valid log entries found in any of the provided files");
        }

        return allEntries;
    }

    private List<LogEntry> processFile(String filePath, HttpClientManager httpClient) {
        if (isRemoteFile(filePath)) {
            return processRemoteFile(filePath, httpClient);
        } else {
            return processLocalFile(filePath);
        }
    }

    private List<LogEntry> processLocalFile(String filePath) {
        Path path = Paths.get(filePath);
        List<LogEntry> entries = new ArrayList<>();

        try (Stream<String> lines = Files.lines(path)) {
            lines.forEach(line -> processLogLine(line, entries));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read local file: " + filePath, e);
        }

        return entries;
    }

    private List<LogEntry> processRemoteFile(String url, HttpClientManager httpClient) {
        List<LogEntry> entries = new ArrayList<>();

        try (Stream<String> lines = httpClient.downloadFileAsStream(url)) {
            lines.forEach(line -> processLogLine(line, entries));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to process remote file: " + url, e);
        }

        return entries;
    }

    private void processLogLine(String line, List<LogEntry> entries) {
        try {
            LogEntry entry = logEntryParser.parse(line);
            if (entry != null) {
                entries.add(entry);
            }
        } catch (Exception e) {
            logger.warn("Failed to parse log line, skipping: {} - {}", line, e.getMessage());
        }
    }

    private boolean isRemoteFile(String filePath) {
        return filePath.startsWith("http://") || filePath.startsWith("https://");
    }
}
