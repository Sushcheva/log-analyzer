package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.util.Locale;

public class MarkdownFormatter extends TextFormatter implements Formatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(MarkdownFormatter.class);

    protected LoggerWrapper getLogger() {
        return logger;
    }

    @Override
    protected String getFormatName() {
        return "Markdown";
    }

    @Override
    public void save(String content, String outputPath) {
        saveToFile(content, outputPath, "Markdown");
    }

    @Override
    protected void appendHeader(StringBuilder sb) {
        sb.append("# Анализ логов NGINX\n\n");
        sb.append("> Отчет сгенерирован автоматически анализатором логов\n\n");
    }

    @Override
    protected void appendGeneralInfo(StringBuilder sb, AnalysisResult result) {
        sb.append("## Общая информация\n\n");
        sb.append("| Метрика | Значение |\n");
        sb.append("|:--------|---------:|\n");
        sb.append("| Файл(-ы) | `").append(String.join("`, `", result.files())).append("` |\n");
        sb.append("| Общее количество запросов | ")
                .append(formatNumber(result.totalRequestsCount()))
                .append(" |\n");
        sb.append("| Средний размер ответа | ")
                .append(String.format("%.2f", result.responseSizeInBytes().average()))
                .append("b |\n");
        sb.append("| Максимальный размер ответа | ")
                .append(formatNumber((long) result.responseSizeInBytes().max()))
                .append("b |\n");
        sb.append("| 95-й перцентиль размера ответа | ")
                .append(String.format("%.1f", result.responseSizeInBytes().p95()))
                .append("b |\n");
        sb.append("\n");
    }

    @Override
    protected void appendResources(StringBuilder sb, AnalysisResult result) {
        if (result.resources().isEmpty()) return;
        sb.append("## Запрашиваемые ресурсы\n\n");
        sb.append("Топ-10 наиболее часто запрашиваемых ресурсов:\n\n");
        sb.append("| Ресурс | Количество запросов |\n");
        sb.append("|:-------|-------------------:|\n");
        for (var r : result.resources()) {
            sb.append("| `")
                    .append(r.resource())
                    .append("` | ")
                    .append(formatNumber(r.totalRequestsCount()))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    @Override
    protected void appendResponseCodes(StringBuilder sb, AnalysisResult result) {
        if (result.responseCodes().isEmpty()) return;
        sb.append("## Коды ответа\n\n");
        sb.append("| Код | Описание | Количество | Доля |\n");
        sb.append("|:---:|:---------|-----------:|-----:|\n");
        for (var c : result.responseCodes()) {
            double pct = c.totalResponsesCount() * 100.0 / result.totalRequestsCount();
            sb.append("| **")
                    .append(c.code())
                    .append("** | ")
                    .append(getStatusCodeName(c.code()))
                    .append(" | ")
                    .append(formatNumber(c.totalResponsesCount()))
                    .append(" | ")
                    .append(String.format(Locale.US, "%.2f%%", pct))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    @Override
    protected void appendSizeStats(StringBuilder sb, AnalysisResult result) {
        sb.append("## Статистика размеров ответов\n\n");
        sb.append("| Показатель | Значение |\n");
        sb.append("|:-----------|---------:|\n");
        sb.append("| Средний размер | ")
                .append(String.format("%.2f", result.responseSizeInBytes().average()))
                .append("b |\n");
        sb.append("| Максимальный размер | ")
                .append(formatNumber((long) result.responseSizeInBytes().max()))
                .append("b |\n");
        sb.append("| 95-й перцентиль | ")
                .append(String.format("%.1f", result.responseSizeInBytes().p95()))
                .append("b |\n");
        sb.append("\n");
    }

    @Override
    protected void appendRequestsPerDate(StringBuilder sb, AnalysisResult result) {
        if (result.requestsPerDate() == null || result.requestsPerDate().isEmpty()) return;
        sb.append("## Распределение запросов по датам\n\n");
        sb.append("| Дата | День недели | Запросы | Доля |\n");
        sb.append("|:-----|:------------|--------:|-----:|\n");
        for (var d : result.requestsPerDate()) {
            sb.append("| ")
                    .append(d.date())
                    .append(" | ")
                    .append(translateWeekday(d.weekday()))
                    .append(" | ")
                    .append(formatNumber(d.totalRequestsCount()))
                    .append(" | ")
                    .append(String.format(Locale.US, "%.2f%%", d.totalRequestsPercentage()))
                    .append(" |\n");
        }
        sb.append("\n");
    }

    @Override
    protected void appendUniqueProtocols(StringBuilder sb, AnalysisResult result) {
        if (result.uniqueProtocols() == null || result.uniqueProtocols().isEmpty()) return;
        sb.append("## Используемые протоколы\n\n");
        for (String p : result.uniqueProtocols()) {
            sb.append("- `").append(p).append("`\n");
        }
        sb.append("\n");
    }

    @Override
    protected void appendFooter(StringBuilder sb) {
        sb.append("---\n");
        sb.append("*Отчет сгенерирован автоматически*\n");
    }
}
