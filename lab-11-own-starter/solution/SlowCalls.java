package lab11;

import java.time.Duration;

/** Gets a report for each slow call. An application can have its own bean of this type. */
public interface SlowCalls {
    void report(String method, Duration time);
}
