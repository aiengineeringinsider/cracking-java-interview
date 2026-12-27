package lab04;

import java.util.*;
import java.util.function.Consumer;

/** Makes a report for each request, with a limit for all that it keeps. */
public final class ReportService {
    static final int LIMIT = 1_000;

    /** The key of a saved report. A record compares its values. */
    record ReportKey(String customer, int month) {}

    // An equal key is not a limit: new customers still add entries. Thus remove the oldest.
    private final Map<ReportKey, byte[]> saved = new LinkedHashMap<>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<ReportKey, byte[]> eldest) {
            return size() > LIMIT;
        }
    };
    private final List<Consumer<String>> listeners = new ArrayList<>();

    public int report(String customer, int month) {
        var progress = new StringBuilder("0%".repeat(2_000));
        Consumer<String> listener = message -> progress.append(message);
        listeners.add(listener);
        try {
            var key = new ReportKey(customer, month);
            byte[] report = saved.computeIfAbsent(key, _ -> new byte[4_096]);
            for (var each : listeners) each.accept("done");
            return report.length;
        } finally {
            listeners.remove(listener);           // Also when the report fails
        }
    }
}
