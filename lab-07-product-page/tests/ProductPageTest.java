package lab07;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import lab07.ProductPage.*;
import org.junit.jupiter.api.*;

@Timeout(30)
class ProductPageTest {
    private static final int DEAD = 3_000;                    // Milliseconds. Nobody waits that long

    /** Services that answer after a pause. A negative pause is a failure. */
    private static class Fake implements Services {
        int price = 0, stock = 0, reviews = 0;
        final AtomicInteger stopped = new AtomicInteger(), now = new AtomicInteger(), most = new AtomicInteger();

        private String answer(String text, int millis) throws Exception {
            if (millis < 0) throw new IOException(text + " service is down");
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                stopped.incrementAndGet();
                throw e;
            }
            return text;
        }
        @Override public String price(String id) throws Exception { return answer("price", price); }
        @Override public String stock(String id) throws Exception { return answer("stock", stock); }
        @Override public String reviews(String id) throws Exception {
            most.accumulateAndGet(now.incrementAndGet(), Math::max);
            try { return answer("reviews", reviews); } finally { now.decrementAndGet(); }
        }
    }

    private final Fake services = new Fake();

    private static long millis(Callable<?> work) throws Exception {
        long start = System.nanoTime();
        work.call();
        return (System.nanoTime() - start) / 1_000_000;
    }

    @Test void loadsAllThree() throws Exception {
        assertEquals(new Page("price", "stock", "reviews"),
            new ProductPage(services, Duration.ofSeconds(5)).load("p1"));
    }

    @Test void callsTheServicesAtTheSameTime() throws Exception {
        services.price = services.stock = services.reviews = 400;
        var page = new ProductPage(services, Duration.ofSeconds(5));
        assertTrue(millis(() -> page.load("p1")) < 1_000, "three calls of 400 ms, one after the other");
    }

    @Test void showsThePageWithoutTheOptionalParts() throws Exception {
        services.stock = -1;
        services.reviews = DEAD;
        var page = new ProductPage(services, Duration.ofMillis(300));
        var loaded = new AtomicReference<Page>();
        assertTrue(millis(() -> { loaded.set(page.load("p1")); return null; }) < 1_500, "too slow");
        assertEquals(new Page("price", "unknown", "no reviews"), loaded.get());
    }

    @Test void saysWhyThereIsNoPrice() {
        services.price = -1;
        services.reviews = DEAD;
        var page = new ProductPage(services, Duration.ofSeconds(10));
        var error = assertThrows(NoPriceException.class, () -> page.load("p1"));
        assertEquals("price service is down", error.getCause().getMessage());
        services.price = DEAD;
        var late = assertThrows(NoPriceException.class,
            () -> new ProductPage(services, Duration.ofMillis(200)).load("p1"));
        assertInstanceOf(TimeoutException.class, late.getCause());
    }

    @Test void leavesNoCallBehind() throws Exception {
        services.stock = services.reviews = DEAD;
        new ProductPage(services, Duration.ofMillis(200)).load("p1");
        assertEquals(2, services.stopped.get(), "calls that were interrupted");
    }

    @Test void aDeadReviewServiceDoesNotStopTheShop() throws Exception {
        services.reviews = DEAD;
        var page = new ProductPage(services, Duration.ofMillis(300));
        long time = millis(() -> {
            try (var users = Executors.newVirtualThreadPerTaskExecutor()) {
                for (int i = 0; i < 200; i++) users.submit(() -> page.load("p1"));
            }
            return null;
        });
        assertTrue(time < 2_000, "200 pages needed " + time + " ms");
        assertTrue(services.most.get() <= ProductPage.MOST_REVIEW_CALLS,
            services.most.get() + " calls to the reviews at the same time");
    }
}
