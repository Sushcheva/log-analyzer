package academy.output;

import academy.cli.AnalyzerConfig;
import academy.cli.OutputFormat;
import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ReportFormatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(ReportFormatter.class);

    private final JsonFormatter jsonFormatter;
    private final MarkdownFormatter markdownFormatter;
    private final AdocFormatter adocFormatter;

    public ReportFormatter(
            JsonFormatter jsonFormatter, MarkdownFormatter markdownFormatter, AdocFormatter adocFormatter) {
        this.jsonFormatter = jsonFormatter;
        this.markdownFormatter = markdownFormatter;
        this.adocFormatter = adocFormatter;
    }

    public void formatAndSave(AnalysisResult result, AnalyzerConfig config) {
        try {
            logger.info("Formatting analysis results as {}...", config.getOutputFormat());

            String formattedContent = formatContent(result, config.getOutputFormat());
            saveToFile(formattedContent, config.getOutputPath());

            logger.debug("Successfully formatted and saved report to: {}", config.getOutputPath());

        } catch (Exception e) {
            logger.error("Failed to format and save report: {}", e.getMessage(), e);
            throw new RuntimeException("Report formatting failed: " + e.getMessage(), e);
        }
    }

    private String formatContent(AnalysisResult result, OutputFormat outputFormat) {
        switch (outputFormat) {
            case JSON:
                return jsonFormatter.format(result);

            case MARKDOWN:
                return markdownFormatter.format(result);

            case ADOC:
                return adocFormatter.format(result);

            default:
                throw new IllegalArgumentException("Unsupported output format: " + outputFormat);
        }
    }

    void saveToFile(String content, String outputPath) throws IOException {
        try {
            Path path = Paths.get(outputPath);

            createDirectoriesIfNeeded(path);

            Files.deleteIfExists(path);
            Files.writeString(path, content);

            logger.info("Report successfully saved to: {}", outputPath);
            logger.debug("Report size: {} characters", content.length());

        } catch (IOException e) {
            logger.error("Failed to save report to file: {} - {}", outputPath, e.getMessage());
            throw new IOException("Cannot save report to: " + outputPath, e);
        }
    }

    private void createDirectoriesIfNeeded(Path path) throws IOException {
        Path parentDir = path.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                Files.createDirectories(parentDir);
                logger.debug("Created directories: {}", parentDir);
            } catch (IOException e) {
                throw new IOException("Cannot create directory: " + parentDir, e);
            }
        }
    }
}
