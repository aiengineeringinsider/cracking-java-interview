package lab04;

import java.util.*;
import java.util.function.Consumer;

/** Makes a report for each request. It has two memory leaks. Find both. */
public final class ReportService {
    /** The key of a saved report. */
    static final class ReportKey {
        final String customer; final int month;
        ReportKey(String customer, int month) { this.customer = customer; this.month = month; }
    }

    private final Map<ReportKey, byte[]> saved = new HashMap<>();
    private final List<Consumer<String>> listeners = new ArrayList<>();

    public int report(String customer, int month) {
        var progress = new StringBuilder("0%".repeat(2_000));
        listeners.add(message -> progress.append(message));

        var key = new ReportKey(customer, month);
        byte[] report = saved.computeIfAbsent(key, _ -> new byte[4_096]);

        for (var listener : listeners.subList(Math.max(0, listeners.size() - 5), listeners.size()))
            listener.accept("done");
        return report.length;
    }
}
