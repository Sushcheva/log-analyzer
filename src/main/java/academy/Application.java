package academy;

import academy.cli.AnalyzerConfig;
import academy.cli.OutputFormat;
import academy.core.LogAnalyzerService;
import academy.core.LogFileProcessor;
import academy.output.FormatterFactory;
import academy.stats.StatisticsCollector;
import academy.util.DateUtils;
import academy.util.PathValidator;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "log-analyzer",
        version = "1.0",
        description = "NGINX log analyzer tool",
        mixinStandardHelpOptions = true)
public class Application implements Runnable {
    private static final Logger logger = LogManager.getLogger(Application.class);

    @Option(
            names = {"--path", "-p"},
            description =
                    "Path to one or more NGINX log files (local or remote). Multiple paths can be separated by commas.",
            required = true)
    private String pathArg;

    @Option(
            names = {"--format", "-f"},
            description = "Output format: json, markdown, adoc",
            required = true)
    private String format;

    @Option(
            names = {"--output", "-o"},
            description = "Output file path",
            required = true)
    private String outputPath;

    @Option(names = "--from", description = "Start date in ISO8601 format")
    private String fromDate;

    @Option(names = "--to", description = "End date in ISO8601 format")
    private String toDate;

    private LocalDateTime parsedFromDate = null;
    private LocalDateTime parsedToDate = null;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        try {
            List<String> filePaths = PathValidator.parseFilePaths(pathArg);

            OutputFormat outputFormat = OutputFormat.fromString(format);

            PathValidator.validateInputFiles(filePaths);
            PathValidator.validateOutputPath(outputPath, outputFormat);

            validateDates();

            AnalyzerConfig config = createConfig(filePaths, outputFormat);

            LogAnalyzerService analyzer = createLogAnalyzerService();
            analyzer.analyze(config);

            logger.info("Analysis completed successfully. Report: {}", outputPath);

        } catch (IllegalArgumentException e) {
            logger.error("Invalid arguments: {}", e.getMessage());
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error during analysis", e);
            throw new CommandLine.ExecutionException(new CommandLine(this), "Analysis failed: " + e.getMessage(), e);
        }
    }

    private void validateDates() {
        if (fromDate != null) {
            String from = fromDate.trim();
            if (from.isEmpty() || "null".equalsIgnoreCase(from)) {
                throw new IllegalArgumentException("--from cannot be empty or 'null'");
            }
            try {
                parsedFromDate = DateUtils.parseIsoDate(from);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "Invalid --from date format: '" + fromDate + "'. Expected ISO format: 2025-01-01T00:00:00");
            }
        }

        if (toDate != null) {
            String to = toDate.trim();
            if (to.isEmpty() || "null".equalsIgnoreCase(to)) {
                throw new IllegalArgumentException("--to cannot be empty or 'null'");
            }
            try {
                parsedToDate = DateUtils.parseIsoDate(to);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid --to date format: '" + toDate + "'. Expected ISO format");
            }
        }

        if (parsedFromDate != null && parsedToDate != null) {
            DateUtils.validateDateRange(parsedFromDate, parsedToDate);
        }
    }

    private AnalyzerConfig createConfig(List<String> filePaths, OutputFormat outputFormat) {
        return new AnalyzerConfig(filePaths, outputFormat, outputPath, parsedFromDate, parsedToDate);
    }

    private LogAnalyzerService createLogAnalyzerService() {
        LogFileProcessor fileProcessor = new LogFileProcessor();
        StatisticsCollector statisticsCollector = new StatisticsCollector();
        FormatterFactory formatterFactory = new FormatterFactory();

        return new LogAnalyzerService(fileProcessor, statisticsCollector, formatterFactory);
    }
}
