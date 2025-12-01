package academy.core;

import academy.cli.AnalyzerConfig;
import academy.output.Formatter;
import academy.output.FormatterFactory;
import academy.stats.AnalysisResult;
import academy.stats.StatisticsCollector;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogAnalyzerService {

    private static final Logger logger = LogManager.getLogger(LogAnalyzerService.class);

    private final LogFileProcessor logFileProcessor;
    private final StatisticsCollector statisticsCollector;
    private final FormatterFactory formatterFactory;

    public LogAnalyzerService(
            LogFileProcessor logFileProcessor,
            StatisticsCollector statisticsCollector,
            FormatterFactory formatterFactory) {
        this.logFileProcessor = logFileProcessor;
        this.statisticsCollector = statisticsCollector;
        this.formatterFactory = formatterFactory;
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

            Formatter formatter = formatterFactory.createFormatter(config.outputFormat());
            String formattedContent = formatter.format(analysisResult);
            formatter.save(formattedContent, config.outputPath());

            logger.info("Analysis completed successfully. Report saved to: {}", config.outputPath());

        } catch (Exception e) {
            logger.error("Analysis failed: {}", e.getMessage(), e);
            throw new RuntimeException("Analysis failed: " + e.getMessage(), e);
        }
    }
}
