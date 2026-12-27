package lab08;

import java.time.Duration;
import java.util.function.LongSupplier;

/** A rate limiter. The bucket holds time: a call costs the time that makes one token. */
public final class TokenBucket {
    private final long cost, full;                    // In nanoseconds
    private final LongSupplier clock;
    private long credit, last;

    /** Permits a burst of this size, and then one call in each period. */
    public TokenBucket(int burst, Duration period, LongSupplier clock) {
        this.cost = period.toNanos();
        this.full = burst * cost;
        this.clock = clock;
        this.credit = full;
        this.last = clock.getAsLong();
    }

    /** True if the call is permitted now. Never waits. */
    public synchronized boolean tryAcquire() {
        long now = clock.getAsLong();
        credit = Math.min(full, credit + now - last);  // Fill the bucket when somebody looks
        last = now;
        if (credit < cost) return false;
        credit -= cost;
        return true;
    }
}
