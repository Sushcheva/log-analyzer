package academy.stats;

import java.util.List;

public record AnalysisResult(
        List<String> files,
        int totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<DateStats> requestsPerDate,
        List<String> uniqueProtocols) {

    public record ResponseSizeStats(double average, double max, double p95) {}

    public record ResourceStats(String resource, int totalRequestsCount) {}

    public record ResponseCodeStats(int code, int totalResponsesCount) {}

    public record DateStats(String date, String weekday, int totalRequestsCount, double totalRequestsPercentage) {}
}
