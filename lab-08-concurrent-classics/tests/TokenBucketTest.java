package lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.api.Test;

class TokenBucketTest {
    private final AtomicLong now = new AtomicLong(1_000);
    private final TokenBucket bucket = new TokenBucket(3, Duration.ofMillis(100), now::get);

    private void pass(long millis) { now.addAndGet(millis * 1_000_000); }

    private int permitted(int calls) {
        int count = 0;
        for (int i = 0; i < calls; i++) if (bucket.tryAcquire()) count++;
        return count;
    }

    @Test void permitsABurstAndThenStops() { assertEquals(3, permitted(10)); }

    @Test void makesOneTokenInEachPeriod() {
        permitted(3);
        pass(99);
        assertEquals(0, permitted(1));
        pass(1);
        assertEquals(1, permitted(5));
        pass(250);
        assertEquals(2, permitted(5));
        pass(50);
        assertEquals(1, permitted(5), "the 50 ms from before must not be lost");
    }

    @Test void aLongPauseDoesNotSaveMoreThanTheBurst() {
        permitted(3);
        pass(3_600_000);
        assertEquals(3, permitted(100));
    }

    @Test void manyThreadsGetTheSameNumberOfTokens() {
        var bucket = new TokenBucket(500, Duration.ofSeconds(1), now::get);
        var permitted = new LongAdder();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 5_000; i++) pool.submit(() -> { if (bucket.tryAcquire()) permitted.increment(); });
        }
        assertEquals(500, permitted.sum());
    }
}
