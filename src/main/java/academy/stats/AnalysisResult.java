package academy.stats;

import java.util.List;

public class AnalysisResult {
    private final List<String> files;
    private final int totalRequestsCount;
    private final ResponseSizeStats responseSizeInBytes;
    private final List<ResourceStats> resources;
    private final List<ResponseCodeStats> responseCodes;
    private final List<DateStats> requestsPerDate;
    private final List<String> uniqueProtocols;

    public AnalysisResult(
            List<String> files,
            int totalRequestsCount,
            ResponseSizeStats responseSizeInBytes,
            List<ResourceStats> resources,
            List<ResponseCodeStats> responseCodes,
            List<DateStats> requestsPerDate,
            List<String> uniqueProtocols) {
        this.files = files;
        this.totalRequestsCount = totalRequestsCount;
        this.responseSizeInBytes = responseSizeInBytes;
        this.resources = resources;
        this.responseCodes = responseCodes;
        this.requestsPerDate = requestsPerDate;
        this.uniqueProtocols = uniqueProtocols;
    }

    public List<String> getFiles() {
        return files;
    }

    public int getTotalRequestsCount() {
        return totalRequestsCount;
    }

    public ResponseSizeStats getResponseSizeInBytes() {
        return responseSizeInBytes;
    }

    public List<ResourceStats> getResources() {
        return resources;
    }

    public List<ResponseCodeStats> getResponseCodes() {
        return responseCodes;
    }

    public List<DateStats> getRequestsPerDate() {
        return requestsPerDate;
    }

    public List<String> getUniqueProtocols() {
        return uniqueProtocols;
    }

    public static class ResponseSizeStats {
        private final double average;
        private final double max;
        private final double p95;

        public ResponseSizeStats(double average, double max, double p95) {
            this.average = average;
            this.max = max;
            this.p95 = p95;
        }

        public double getAverage() {
            return average;
        }

        public double getMax() {
            return max;
        }

        public double getP95() {
            return p95;
        }
    }

    public static class ResourceStats {
        private final String resource;
        private final int totalRequestsCount;

        public ResourceStats(String resource, int totalRequestsCount) {
            this.resource = resource;
            this.totalRequestsCount = totalRequestsCount;
        }

        public String getResource() {
            return resource;
        }

        public int getTotalRequestsCount() {
            return totalRequestsCount;
        }
    }

    public static class ResponseCodeStats {
        private final int code;
        private final int totalResponsesCount;

        public ResponseCodeStats(int code, int totalResponsesCount) {
            this.code = code;
            this.totalResponsesCount = totalResponsesCount;
        }

        public int getCode() {
            return code;
        }

        public int getTotalResponsesCount() {
            return totalResponsesCount;
        }
    }

    public static class DateStats {
        private final String date;
        private final String weekday;
        private final int totalRequestsCount;
        private final double totalRequestsPercentage;

        public DateStats(String date, String weekday, int totalRequestsCount, double totalRequestsPercentage) {
            this.date = date;
            this.weekday = weekday;
            this.totalRequestsCount = totalRequestsCount;
            this.totalRequestsPercentage = totalRequestsPercentage;
        }

        public String getDate() {
            return date;
        }

        public String getWeekday() {
            return weekday;
        }

        public int getTotalRequestsCount() {
            return totalRequestsCount;
        }

        public double getTotalRequestsPercentage() {
            return totalRequestsPercentage;
        }
    }
}
