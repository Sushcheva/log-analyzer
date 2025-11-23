package academy.output;

import academy.stats.AnalysisResult;

public interface Formatter {

    String format(AnalysisResult result);

    void save(String content, String outputPath);
}
