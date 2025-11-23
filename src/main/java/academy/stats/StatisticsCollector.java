package academy.stats;

import academy.cli.AnalyzerConfig;
import academy.core.LogEntry;
import academy.util.DateUtils;
import academy.util.StatisticsHelper;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsCollector {
    private final PercentileCalculator percentileCalculator;

    public StatisticsCollector(PercentileCalculator percentileCalculator) {
        this.percentileCalculator = percentileCalculator;
    }

    public AnalysisResult collectStatistics(List<LogEntry> logEntries, AnalyzerConfig config) {
        List<LogEntry> filteredEntries = filterByDate(logEntries, config);

        int totalRequests = filteredEntries.size();

        AnalysisResult.ResponseSizeStats sizeStats = calculateSizeStats(filteredEntries);

        List<AnalysisResult.ResourceStats> resources = calculateTopResources(filteredEntries);

        List<AnalysisResult.ResponseCodeStats> responseCodes = calculateResponseCodes(filteredEntries);

        List<AnalysisResult.DateStats> requestsPerDate = calculateRequestsPerDate(filteredEntries, totalRequests);

        List<String> uniqueProtocols = calculateUniqueProtocols(filteredEntries);

        return new AnalysisResult(
                config.getFilePaths().stream()
                        .map(raw -> {
                            if (raw.contains("://")) {
                                int lastSlash = raw.lastIndexOf('/');
                                return lastSlash != -1 ? raw.substring(lastSlash + 1) : raw;
                            } else {
                                try {
                                    return Paths.get(raw).getFileName().toString();
                                } catch (Exception e) {
                                    return raw;
                                }
                            }
                        })
                        .toList(),
                totalRequests,
                sizeStats,
                resources,
                responseCodes,
                requestsPerDate,
                uniqueProtocols);
    }

    private List<LogEntry> filterByDate(List<LogEntry> entries, AnalyzerConfig config) {
        return entries.stream()
                .filter(entry -> DateUtils.isInRange(entry.getTimeLocal(), config.getFromDate(), config.getToDate()))
                .collect(Collectors.toList());
    }

    private AnalysisResult.ResponseSizeStats calculateSizeStats(List<LogEntry> entries) {
        var validSizes = entries.stream()
                .map(LogEntry::getBodyBytesSent)
                .filter(size -> size > 0)
                .collect(Collectors.toList());

        if (validSizes.isEmpty()) {
            return new AnalysisResult.ResponseSizeStats(0, 0, 0);
        }

        long max = validSizes.stream().mapToLong(Long::longValue).max().orElse(0);
        double avg = validSizes.stream().mapToLong(Long::longValue).average().orElse(0);
        double p95 = percentileCalculator.calculateP95(entries);

        return new AnalysisResult.ResponseSizeStats(
                StatisticsHelper.round(avg), StatisticsHelper.round(max), StatisticsHelper.round(p95));
    }

    private List<AnalysisResult.ResourceStats> calculateTopResources(List<LogEntry> entries) {
        Map<String, Long> resourceCounts =
                entries.stream().collect(Collectors.groupingBy(LogEntry::getResource, Collectors.counting()));

        return resourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> new AnalysisResult.ResourceStats(
                        entry.getKey(), entry.getValue().intValue()))
                .collect(Collectors.toList());
    }

    private List<AnalysisResult.ResponseCodeStats> calculateResponseCodes(List<LogEntry> entries) {
        Map<Integer, Long> codeCounts =
                entries.stream().collect(Collectors.groupingBy(LogEntry::getStatus, Collectors.counting()));

        return codeCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .map(entry -> new AnalysisResult.ResponseCodeStats(
                        entry.getKey(), entry.getValue().intValue()))
                .collect(Collectors.toList());
    }

    private List<AnalysisResult.DateStats> calculateRequestsPerDate(List<LogEntry> entries, int totalRequests) {
        if (entries.isEmpty()) {
            return List.of();
        }

        Map<LocalDate, Long> dateCounts = entries.stream()
                .collect(Collectors.groupingBy(entry -> entry.getTimeLocal().toLocalDate(), Collectors.counting()));

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter weekdayFormatter = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);

        return dateCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    LocalDate date = entry.getKey();
                    int count = entry.getValue().intValue();
                    double percentage = totalRequests > 0 ? (count * 100.0) / totalRequests : 0;

                    return new AnalysisResult.DateStats(
                            date.format(dateFormatter),
                            date.format(weekdayFormatter),
                            count,
                            StatisticsHelper.round(percentage));
                })
                .collect(Collectors.toList());
    }

    private List<String> calculateUniqueProtocols(List<LogEntry> entries) {
        return entries.stream()
                .map(LogEntry::getProtocol)
                .filter(protocol -> !protocol.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
