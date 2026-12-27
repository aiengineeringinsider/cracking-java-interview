package lab07;

import java.time.Duration;
import java.util.concurrent.*;

/** Loads the data for a product page from three services. */
public final class ProductPage {
    public record Page(String price, String stock, String reviews) {}

    /** The page has no price, thus it cannot be shown. The cause says why. */
    public static final class NoPriceException extends Exception {
        public NoPriceException(Throwable cause) { super("no price", cause); }
    }

    /** At most this number of calls to the reviews at the same time. */
    public static final int MOST_REVIEW_CALLS = 10;

    private final Services services;
    private final Duration limit;
    private final Semaphore reviewCalls = new Semaphore(MOST_REVIEW_CALLS);

    public ProductPage(Services services, Duration limit) {
        this.services = services;
        this.limit = limit;
    }

    public Page load(String id) throws NoPriceException, InterruptedException {
        long end = System.nanoTime() + limit.toNanos();          // One limit for the page
        try (var calls = Executors.newVirtualThreadPerTaskExecutor()) {
            var price = calls.submit(() -> services.price(id));
            var stock = calls.submit(() -> services.stock(id));
            var reviews = calls.submit(() -> reviews(id));
            try {
                return new Page(await(price, end), orElse(stock, end, "unknown"),
                    orElse(reviews, end, "no reviews"));
            } catch (ExecutionException e) {
                throw new NoPriceException(e.getCause());
            } catch (TimeoutException e) {
                throw new NoPriceException(e);
            } finally {
                calls.shutdownNow();                             // Interrupts all that still run
            }
        }
    }

    /** If too many calls wait already, a further one does not help. Fail immediately. */
    private String reviews(String id) throws Exception {
        if (!reviewCalls.tryAcquire()) throw new RejectedExecutionException("too many calls");
        try {
            return services.reviews(id);
        } finally {
            reviewCalls.release();
        }
    }

    private static String await(Future<String> call, long end)
            throws ExecutionException, TimeoutException, InterruptedException {
        return call.get(end - System.nanoTime(), TimeUnit.NANOSECONDS);   // Only the rest of the time
    }

    private static String orElse(Future<String> call, long end, String other) throws InterruptedException {
        try {
            return await(call, end);
        } catch (ExecutionException | TimeoutException e) {
            return other;
        }
    }
}
