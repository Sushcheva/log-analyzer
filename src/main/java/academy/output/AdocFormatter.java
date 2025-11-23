package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class AdocFormatter extends TextFormatter implements Formatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(AdocFormatter.class);

    @Override
    public String format(AnalysisResult result) {
        logger.debug("Formatting as AsciiDoc");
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
            logger.debug("AsciiDoc report saved to: {}", outputPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save AsciiDoc report", e);
        }
    }

    private void appendHeader(StringBuilder sb) {
        sb.append("= Анализ логов NGINX\n");
        sb.append(":toc:\n:toclevels: 2\n:numbered:\n\n");
        sb.append("[#overview]\n== Обзор\n\n_Отчет сгенерирован автоматически анализатором логов_\n\n");
    }

    private void appendGeneralInfo(StringBuilder sb, AnalysisResult result) {
        sb.append("[#general]\n== Общая информация\n\n");
        sb.append("[cols=\"1,2\"]\n|===\n| Метрика | Значение\n\n");
        sb.append("| Файл(-ы)\n| `")
                .append(String.join("`, `", result.getFiles()))
                .append("`\n\n");
        sb.append("| Общее количество запросов\n| ")
                .append(formatNumber(result.getTotalRequestsCount()))
                .append("\n\n");
        sb.append("| Средний размер ответа\n| ")
                .append(String.format("%.2f", result.getResponseSizeInBytes().getAverage()))
                .append("b\n\n");
        sb.append("| Максимальный размер ответа\n| ")
                .append(formatNumber((long) result.getResponseSizeInBytes().getMax()))
                .append("b\n\n");
        sb.append("| 95-й перцентиль размера ответа\n| ")
                .append(String.format("%.1f", result.getResponseSizeInBytes().getP95()))
                .append("b\n");
        sb.append("|===\n\n");
    }

    private void appendResources(StringBuilder sb, AnalysisResult result) {
        if (result.getResources().isEmpty()) return;
        sb.append("[#resources]\n== Запрашиваемые ресурсы\n\nТоп-10 наиболее часто запрашиваемых ресурсов:\n\n");
        sb.append("[cols=\"2,1\"]\n|===\n| Ресурс | Количество запросов\n\n");
        for (var r : result.getResources()) {
            sb.append("| `").append(r.getResource()).append("`\n");
            sb.append("| ").append(formatNumber(r.getTotalRequestsCount())).append("\n\n");
        }
        sb.append("|===\n\n");
    }

    private void appendResponseCodes(StringBuilder sb, AnalysisResult result) {
        if (result.getResponseCodes().isEmpty()) return;
        sb.append("[#response-codes]\n== Коды ответа\n\n");
        sb.append("[cols=\"1,2,1,1\"]\n|===\n| Код | Описание | Количество | Доля\n\n");
        for (var c : result.getResponseCodes()) {
            double pct = c.getTotalResponsesCount() * 100.0 / result.getTotalRequestsCount();
            sb.append("| ").append(c.getCode()).append("\n");
            sb.append("| ").append(getStatusCodeName(c.getCode())).append("\n");
            sb.append("| ").append(formatNumber(c.getTotalResponsesCount())).append("\n");
            sb.append("| ").append(String.format(Locale.US, "%.2f%%", pct)).append("\n\n");
        }
        sb.append("|===\n\n");
    }

    private void appendSizeStats(StringBuilder sb, AnalysisResult result) {
        sb.append("[#size-stats]\n== Статистика размеров ответов\n\n");
        sb.append("[cols=\"1,1\"]\n|===\n| Показатель | Значение\n\n");
        sb.append("| Средний размер\n| ")
                .append(String.format("%.2f", result.getResponseSizeInBytes().getAverage()))
                .append("b\n\n");
        sb.append("| Максимальный размер\n| ")
                .append(formatNumber((long) result.getResponseSizeInBytes().getMax()))
                .append("b\n\n");
        sb.append("| 95-й перцентиль\n| ")
                .append(String.format("%.1f", result.getResponseSizeInBytes().getP95()))
                .append("b\n");
        sb.append("|===\n\n");
    }

    private void appendRequestsPerDate(StringBuilder sb, AnalysisResult result) {
        if (result.getRequestsPerDate() == null || result.getRequestsPerDate().isEmpty()) return;
        sb.append("[#requests-by-date]\n== Распределение запросов по датам\n\n");
        sb.append("[cols=\"1,1,1,1\"]\n|===\n| Дата | День недели | Запросы | Доля\n\n");
        for (var d : result.getRequestsPerDate()) {
            sb.append("| ").append(d.getDate()).append("\n");
            sb.append("| ").append(translateWeekday(d.getWeekday())).append("\n");
            sb.append("| ").append(formatNumber(d.getTotalRequestsCount())).append("\n");
            sb.append("| ")
                    .append(String.format(Locale.US, "%.2f%%", d.getTotalRequestsPercentage()))
                    .append("\n\n");
        }
        sb.append("|===\n\n");
    }

    private void appendUniqueProtocols(StringBuilder sb, AnalysisResult result) {
        if (result.getUniqueProtocols() == null || result.getUniqueProtocols().isEmpty()) return;
        sb.append("[#protocols]\n== Используемые протоколы\n\n");
        for (String p : result.getUniqueProtocols()) {
            sb.append("* `").append(p).append("`\n");
        }
        sb.append("\n");
    }

    private void appendFooter(StringBuilder sb) {
        sb.append("---\n_Отчет сгенерирован автоматически_\n");
    }
}
