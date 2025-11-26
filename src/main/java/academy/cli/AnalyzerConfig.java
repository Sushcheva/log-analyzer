package academy.cli;

import java.time.LocalDateTime;
import java.util.List;

public record AnalyzerConfig(
        List<String> filePaths,
        OutputFormat outputFormat,
        String outputPath,
        LocalDateTime fromDate,
        LocalDateTime toDate) {

    @Override
    public String toString() {
        return String.format(
                "AnalyzerConfig{files=%s, format=%s, output=%s, from=%s, to=%s}",
                filePaths, outputFormat, outputPath, fromDate, toDate);
    }
}
