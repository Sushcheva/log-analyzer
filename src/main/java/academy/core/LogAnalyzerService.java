package academy.core;

import academy.cli.AnalyzerConfig;
import academy.output.ReportFormatter;
import academy.stats.AnalysisResult;
import academy.stats.StatisticsCollector;
import academy.util.LoggerWrapper;
import java.util.List;

public class LogAnalyzerService {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(LogAnalyzerService.class);

    private final LogFileProcessor logFileProcessor;
    private final StatisticsCollector statisticsCollector;
    private final ReportFormatter reportFormatter;

    public LogAnalyzerService(
            LogFileProcessor logFileProcessor,
            StatisticsCollector statisticsCollector,
            ReportFormatter reportFormatter) {
        this.logFileProcessor = logFileProcessor;
        this.statisticsCollector = statisticsCollector;
        this.reportFormatter = reportFormatter;
    }

    public void analyze(AnalyzerConfig config) {
        try {
            logger.info("Processing {} files", config.filePaths().size());

            List<LogEntry> logEntries = logFileProcessor.processFiles(config.filePaths());

            if (logEntries.isEmpty()) {
                logger.warn("No valid log entries found in the provided files");
            } else {
                logger.info("Successfully parsed {} log entries", logEntries.size());
            }

            AnalysisResult analysisResult = statisticsCollector.collectStatistics(logEntries, config);
            logger.info("Total parsed: " + logEntries.size());

            reportFormatter.formatAndSave(analysisResult, config);

            logger.info("Analysis completed successfully");

        } catch (Exception e) {
            logger.error("Analysis failed: {}", e.getMessage(), e);
            throw new RuntimeException("Analysis failed: " + e.getMessage(), e);
        }
    }
}
