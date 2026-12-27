package lab07;

import java.time.Duration;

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

    public ProductPage(Services services, Duration limit) {
        this.services = services;
        this.limit = limit;
    }

    /**
     * TODO: call the three services at the same time, with one time limit for the page.
     * Without a price, throw NoPriceException. Without stock, use "unknown".
     * Without reviews, use "no reviews". Leave no call behind.
     */
    public Page load(String id) throws NoPriceException, InterruptedException {
        try {
            return new Page(services.price(id), services.stock(id), services.reviews(id));
        } catch (Exception e) {
            throw new NoPriceException(e);
        }
    }
}
