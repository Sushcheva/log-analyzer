package academy.cli;

import java.time.LocalDateTime;
import java.util.List;

public class AnalyzerConfig {
    private final List<String> filePaths;
    private final OutputFormat outputFormat;
    private final String outputPath;
    private final LocalDateTime fromDate;
    private final LocalDateTime toDate;

    public AnalyzerConfig(
            List<String> filePaths,
            OutputFormat outputFormat,
            String outputPath,
            LocalDateTime fromDate,
            LocalDateTime toDate) {
        this.filePaths = filePaths;
        this.outputFormat = outputFormat;
        this.outputPath = outputPath;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    public List<String> getFilePaths() {
        return filePaths;
    }

    public OutputFormat getOutputFormat() {
        return outputFormat;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public LocalDateTime getToDate() {
        return toDate;
    }

    @Override
    public String toString() {
        return String.format(
                "AnalyzerConfig{files=%s, format=%s, output=%s, from=%s, to=%s}",
                filePaths, outputFormat, outputPath, fromDate, toDate);
    }
}
