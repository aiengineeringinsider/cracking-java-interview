package lab08;

import java.time.Duration;
import java.util.function.LongSupplier;

/** A rate limiter. */
public final class TokenBucket {
    /** Permits a burst of this size, and then one call in each period. The clock gives nanoseconds. */
    public TokenBucket(int burst, Duration period, LongSupplier clock) {}

    /** True if the call is permitted now. Never waits. */
    public boolean tryAcquire() { throw new UnsupportedOperationException("TODO: tryAcquire"); }
}
