package academy.output;

import academy.stats.AnalysisResult;
import academy.util.LoggerWrapper;
import java.util.Locale;

public class AdocFormatter extends TextFormatter implements Formatter {

    private static final LoggerWrapper logger = LoggerWrapper.getLogger(AdocFormatter.class);

    protected LoggerWrapper getLogger() {
        return logger;
    }

    @Override
    protected String getFormatName() {
        return "AsciiDoc";
    }

    @Override
    public void save(String content, String outputPath) {
        saveToFile(content, outputPath, "AsciiDoc");
    }

    @Override
    protected void appendHeader(StringBuilder sb) {
        sb.append("= Анализ логов NGINX\n");
        sb.append(":toc:\n:toclevels: 2\n:numbered:\n\n");
        sb.append("[#overview]\n== Обзор\n\n_Отчет сгенерирован автоматически анализатором логов_\n\n");
    }

    @Override
    protected void appendGeneralInfo(StringBuilder sb, AnalysisResult result) {
        sb.append("[#general]\n== Общая информация\n\n");
        sb.append("[cols=\"1,2\"]\n|===\n| Метрика | Значение\n\n");
        sb.append("| Файл(-ы)\n| `").append(String.join("`, `", result.files())).append("`\n\n");
        sb.append("| Общее количество запросов\n| ")
                .append(formatNumber(result.totalRequestsCount()))
                .append("\n\n");
        sb.append("| Средний размер ответа\n| ")
                .append(String.format("%.2f", result.responseSizeInBytes().average()))
                .append("b\n\n");
        sb.append("| Максимальный размер ответа\n| ")
                .append(formatNumber((long) result.responseSizeInBytes().max()))
                .append("b\n\n");
        sb.append("| 95-й перцентиль размера ответа\n| ")
                .append(String.format("%.1f", result.responseSizeInBytes().p95()))
                .append("b\n");
        sb.append("|===\n\n");
    }

    @Override
    protected void appendResources(StringBuilder sb, AnalysisResult result) {
        if (result.resources().isEmpty()) return;
        sb.append("[#resources]\n== Запрашиваемые ресурсы\n\nТоп-10 наиболее часто запрашиваемых ресурсов:\n\n");
        sb.append("[cols=\"2,1\"]\n|===\n| Ресурс | Количество запросов\n\n");
        for (var r : result.resources()) {
            sb.append("| `").append(r.resource()).append("`\n");
            sb.append("| ").append(formatNumber(r.totalRequestsCount())).append("\n\n");
        }
        sb.append("|===\n\n");
    }

    @Override
    protected void appendResponseCodes(StringBuilder sb, AnalysisResult result) {
        if (result.responseCodes().isEmpty()) return;
        sb.append("[#response-codes]\n== Коды ответа\n\n");
        sb.append("[cols=\"1,2,1,1\"]\n|===\n| Код | Описание | Количество | Доля\n\n");
        for (var c : result.responseCodes()) {
            double pct = c.totalResponsesCount() * 100.0 / result.totalRequestsCount();
            sb.append("| ").append(c.code()).append("\n");
            sb.append("| ").append(getStatusCodeName(c.code())).append("\n");
            sb.append("| ").append(formatNumber(c.totalResponsesCount())).append("\n");
            sb.append("| ").append(String.format(Locale.US, "%.2f%%", pct)).append("\n\n");
        }
        sb.append("|===\n\n");
    }

    @Override
    protected void appendSizeStats(StringBuilder sb, AnalysisResult result) {
        sb.append("[#size-stats]\n== Статистика размеров ответов\n\n");
        sb.append("[cols=\"1,1\"]\n|===\n| Показатель | Значение\n\n");
        sb.append("| Средний размер\n| ")
                .append(String.format("%.2f", result.responseSizeInBytes().average()))
                .append("b\n\n");
        sb.append("| Максимальный размер\n| ")
                .append(formatNumber((long) result.responseSizeInBytes().max()))
                .append("b\n\n");
        sb.append("| 95-й перцентиль\n| ")
                .append(String.format("%.1f", result.responseSizeInBytes().p95()))
                .append("b\n");
        sb.append("|===\n\n");
    }

    @Override
    protected void appendRequestsPerDate(StringBuilder sb, AnalysisResult result) {
        if (result.requestsPerDate() == null || result.requestsPerDate().isEmpty()) return;
        sb.append("[#requests-by-date]\n== Распределение запросов по датам\n\n");
        sb.append("[cols=\"1,1,1,1\"]\n|===\n| Дата | День недели | Запросы | Доля\n\n");
        for (var d : result.requestsPerDate()) {
            sb.append("| ").append(d.date()).append("\n");
            sb.append("| ").append(translateWeekday(d.weekday())).append("\n");
            sb.append("| ").append(formatNumber(d.totalRequestsCount())).append("\n");
            sb.append("| ")
                    .append(String.format(Locale.US, "%.2f%%", d.totalRequestsPercentage()))
                    .append("\n\n");
        }
        sb.append("|===\n\n");
    }

    @Override
    protected void appendUniqueProtocols(StringBuilder sb, AnalysisResult result) {
        if (result.uniqueProtocols() == null || result.uniqueProtocols().isEmpty()) return;
        sb.append("[#protocols]\n== Используемые протоколы\n\n");
        for (String p : result.uniqueProtocols()) {
            sb.append("* `").append(p).append("`\n");
        }
        sb.append("\n");
    }

    @Override
    protected void appendFooter(StringBuilder sb) {
        sb.append("---\n_Отчет сгенерирован автоматически_\n");
    }
}
