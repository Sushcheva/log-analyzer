package academy.stats;

import academy.core.LogEntry;
import com.tdunning.math.stats.TDigest;
import java.util.List;

public class PercentileCalculator {

    public double calculateP95(List<LogEntry> entries) {
        if (entries.isEmpty()) return 0;

        TDigest digest = TDigest.createDigest(100);

        for (LogEntry entry : entries) {
            long size = entry.getBodyBytesSent();
            if (size > 0) {
                digest.add(size);
            }
        }

        return digest.size() == 0 ? 0 : digest.quantile(0.95);
    }
}
