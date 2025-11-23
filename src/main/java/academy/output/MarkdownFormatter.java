package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class MarkdownFormatter extends TextFormatter implements Formatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(MarkdownFormatter.class);

    @Override
    public String format(AnalysisResult result) {
        logger.debug("Formatting as Markdown");
        StringBuilder sb = new StringBuilder();

        appendHeader(sb);
        appendGeneralInfo(sb, result);
        appendResources(sb, result);
        appendResponseCodes(sb, result);
        appendSizeStats(sb, result);
        appendRequestsPerDate(sb, result);
        appendUniqueProtocols(sb, result);
        appendFooter(sb);

        return sb.toString();
    }

    @Override
    public void save(String content, String outputPath) {
        try {
            Path path = Paths.get(outputPath);
            Files.createDirectories(path.getParent());
            Files.deleteIfExists(path);
            Files.writeString(path, content);
            logger.debug("Markdown report saved to: {}", outputPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save Markdown report", e);
        }
    }

    private void appendHeader(StringBuilder sb) {
        sb.append("# Анализ логов NGINX\n\n");
        sb.append("> Отчет сгенерирован автоматически анализатором логов\n\n");
    }

    private void appendGeneralInfo(StringBuilder sb, AnalysisResult result) {
        sb.append("## Общая информация\n\n");
        sb.append("| Метрика | Значение |\n");
        sb.append("|:--------|---------:|\n");
        sb.append("| Файл(-ы) | `")
                .append(String.join("`, `", result.getFiles()))
                .append("` |\n");
        sb.append("| Общее количество запросов | ")
                .append(formatNumber(result.getTotalRequestsCount()))
                .append(" |\n");
        sb.append("| Средний размер ответа | ")
                .append(String.format("%.2f", result.getResponseSizeInBytes().getAverage()))
                .append("b |\n");
        sb.append("| Максимальный размер ответа | ")
                .append(formatNumber((long) result.getResponseSizeInBytes().getMax()))
                .append("b |\n");
        sb.append("| 95-й перцентиль размера ответа | ")
                .append(String.format("%.1f", result.getResponseSizeInBytes().getP95()))
                .append("b |\n");
        sb.append("\n");
    }

    private void appendResources(StringBuilder sb, AnalysisResult result) {
        if (result.getResources().isEmpty()) return;
        sb.append("## Запрашиваемые ресурсы\n\n");
        sb.append("Топ-10 наиболее часто запрашиваемых ресурсов:\n\n");
        sb.append("| Ресурс | Количество запросов |\n");
        sb.append("|:-------|-------------------:|\n");
        for (var r : result.getResources()) {
            sb.append("| `")
                    .append((r.getResource()))
                    .append("` | ")
                    .append(formatNumber(r.getTotalRequestsCount()))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    private void appendResponseCodes(StringBuilder sb, AnalysisResult result) {
        if (result.getResponseCodes().isEmpty()) return;
        sb.append("## Коды ответа\n\n");
        sb.append("| Код | Описание | Количество | Доля |\n");
        sb.append("|:---:|:---------|-----------:|-----:|\n");
        for (var c : result.getResponseCodes()) {
            double pct = c.getTotalResponsesCount() * 100.0 / result.getTotalRequestsCount();
            sb.append("| **")
                    .append(c.getCode())
                    .append("** | ")
                    .append(getStatusCodeName(c.getCode()))
                    .append(" | ")
                    .append(formatNumber(c.getTotalResponsesCount()))
                    .append(" | ")
                    .append(String.format(Locale.US, "%.2f%%", pct))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    private void appendSizeStats(StringBuilder sb, AnalysisResult result) {
        sb.append("## Статистика размеров ответов\n\n");
        sb.append("| Показатель | Значение |\n");
        sb.append("|:-----------|---------:|\n");
        sb.append("| Средний размер | ")
                .append(String.format("%.2f", result.getResponseSizeInBytes().getAverage()))
                .append("b |\n");
        sb.append("| Максимальный размер | ")
                .append(formatNumber((long) result.getResponseSizeInBytes().getMax()))
                .append("b |\n");
        sb.append("| 95-й перцентиль | ")
                .append(String.format("%.1f", result.getResponseSizeInBytes().getP95()))
                .append("b |\n");
        sb.append("\n");
    }

    private void appendRequestsPerDate(StringBuilder sb, AnalysisResult result) {
        if (result.getRequestsPerDate() == null || result.getRequestsPerDate().isEmpty()) return;
        sb.append("## Распределение запросов по датам\n\n");
        sb.append("| Дата | День недели | Запросы | Доля |\n");
        sb.append("|:-----|:------------|--------:|-----:|\n");
        for (var d : result.getRequestsPerDate()) {
            sb.append("| ")
                    .append(d.getDate())
                    .append(" | ")
                    .append(translateWeekday(d.getWeekday()))
                    .append(" | ")
                    .append(formatNumber(d.getTotalRequestsCount()))
                    .append(" | ")
                    .append(String.format(Locale.US, "%.2f%%", d.getTotalRequestsPercentage()))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    private void appendUniqueProtocols(StringBuilder sb, AnalysisResult result) {
        if (result.getUniqueProtocols() == null || result.getUniqueProtocols().isEmpty()) return;
        sb.append("## Используемые протоколы\n\n");
        for (String p : result.getUniqueProtocols()) {
            sb.append("- `").append(p).append("`\n");
        }
        sb.append("\n");
    }

    private void appendFooter(StringBuilder sb) {
        sb.append("---\n");
        sb.append("*Отчет сгенерирован автоматически*\n");
    }
}
