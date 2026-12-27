package lab16;

import static org.assertj.core.api.Assertions.*;

import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;

/** The breaker alone, without HTTP. The clock moves only if the test wants it. */
class CircuitBreakerTest {
    private final BrokenCatalogTest.MovingClock clock = new BrokenCatalogTest.MovingClock();
    private final CircuitBreaker breaker = new CircuitBreaker(10, 3, Duration.ofSeconds(10), clock);

    private void fail() {
        assertThatIllegalStateException().isThrownBy(
            () -> breaker.call(() -> { throw new IllegalStateException(); }, e -> true));
    }

    private String ask() { return breaker.call(() -> "ok", e -> true); }

    @Test @Timeout(10) void opensAfterThreeFailures() {
        fail(); ask(); fail();
        assertThat(breaker.state()).isEqualTo(CircuitBreaker.State.CLOSED);
        fail();
        assertThat(breaker.state()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThatExceptionOfType(CircuitBreaker.OpenException.class).isThrownBy(this::ask);
    }

    @Test @Timeout(10) void onlyOneCallIsTheTest() throws Exception {
        fail(); fail(); fail();
        clock.now = clock.now.plusSeconds(10);
        var inside = new CountDownLatch(1);
        var finish = new CountDownLatch(1);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var test = pool.submit(() -> breaker.call(() -> { inside.countDown(); await(finish); return "ok"; }, e -> true));
            inside.await();
            var second = catchThrowable(this::ask);
            finish.countDown();
            assertThat(test.get()).isEqualTo("ok");
            assertThat(second).as("second call").isInstanceOf(CircuitBreaker.OpenException.class);
        }
        assertThat(breaker.state()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test @Timeout(10) void aLateAnswerDoesNotCloseIt() throws Exception {
        var inside = new CountDownLatch(1);
        var finish = new CountDownLatch(1);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var old = pool.submit(() -> breaker.call(() -> { inside.countDown(); await(finish); return "ok"; }, e -> true));
            inside.await();
            fail(); fail(); fail();
            finish.countDown();
            old.get();
        }
        assertThat(breaker.state()).isEqualTo(CircuitBreaker.State.OPEN);
    }

    @Test @Timeout(10) void anErrorInTheTestOpensItAgain() {
        fail(); fail(); fail();
        clock.now = clock.now.plusSeconds(10);
        assertThatThrownBy(() -> breaker.call(() -> { throw new OutOfMemoryError("test"); }, e -> true))
            .isInstanceOf(OutOfMemoryError.class);
        assertThat(breaker.state()).isEqualTo(CircuitBreaker.State.OPEN);
    }

    private static void await(CountDownLatch latch) {
        try { latch.await(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
    }
}
