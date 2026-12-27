package lab16;

import java.time.*;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

/** The catalog as the order service sees it: it can fail, and the orders continue. */
@Component
class SafeCatalog {
    private final CatalogClient client;
    private final CircuitBreaker breaker;

    SafeCatalog(CatalogClient client, Clock clock) {
        this.client = client;
        this.breaker = new CircuitBreaker(10, 5, Duration.ofSeconds(10), clock);
    }

    Price price(String isbn) {
        try {
            return new Price(ask(() -> client.book(isbn)).cents(), "catalog");
        } catch (RuntimeException e) {
            return new Price(0, "unknown");                      // At least there is no error
        }
    }

    void reserve(String isbn) {
        ask(() -> { client.reserve(isbn, UUID.randomUUID().toString()); return true; });
    }

    /** Five tries for each error. The second try often helps. */
    private <T> T ask(Supplier<T> call) {
        for (int tries = 1; ; tries++) {
            try {
                return call.get();
            } catch (RuntimeException e) {
                if (tries == 5) throw e;
            }
        }
    }
}
