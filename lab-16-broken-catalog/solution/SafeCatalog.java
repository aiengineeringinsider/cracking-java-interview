package lab16;

import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

/** The catalog as the order service sees it: it can fail, and the orders continue. */
@Component
class SafeCatalog {
    private final CatalogClient client;
    private final RetryTemplate retry;
    private final CircuitBreaker breaker;
    private final Map<String, Long> lastKnown = new ConcurrentHashMap<>();

    SafeCatalog(CatalogClient client, RetryTemplate retry, Clock clock) {
        this.client = client;
        this.retry = retry;
        this.breaker = new CircuitBreaker(10, 5, Duration.ofSeconds(10), clock);
    }

    Price price(String isbn) {
        try {
            long cents = ask(() -> client.book(isbn)).cents();
            lastKnown.put(isbn, cents);
            return new Price(cents, "catalog");
        } catch (HttpClientErrorException.NotFound e) {
            throw e;                                             // An answer, not a failure
        } catch (RuntimeException e) {
            Long cents = lastKnown.get(isbn);
            if (cents == null) throw new NoPriceException(isbn, e);
            return new Price(cents, "last known");
        }
    }

    void reserve(String isbn) {
        String key = UUID.randomUUID().toString();               // One key for all tries
        ask(() -> { client.reserve(isbn, key); return true; });
    }

    /** The retry is outside: each try counts, and an open breaker stops the tries. */
    private <T> T ask(Supplier<T> call) {
        return retry.invoke(() -> breaker.call(call, SafeCatalog::isFailure));
    }

    /** Status 5xx, a refused connection, or no answer in time. A second try can help. */
    static boolean isFailure(Throwable e) {
        return e instanceof HttpServerErrorException || e instanceof ResourceAccessException;
    }
}
