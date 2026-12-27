package lab18;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;
import org.slf4j.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

/** Books in Redis. A problem with Redis is never a problem for the reader. */
@Component
class BookCache {
    private static final Logger log = LoggerFactory.getLogger(BookCache.class);
    private static final String NOT_IN_SHOP = "-", CHANGED = "!";

    /** book is null if the shop does not have it. This is an answer too. */
    record Entry(Book book) {}

    private final StringRedisTemplate redis;
    private final JsonMapper json;
    final LongAdder hits = new LongAdder(), misses = new LongAdder();

    BookCache(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    /** Returns null if the cache does not know. */
    Entry get(String isbn) {
        String value = null;
        try {
            value = redis.opsForValue().get("book:" + isbn);
        } catch (DataAccessException e) {
            log.warn("No answer from the cache: {}", e.getMessage());
        }
        if (value == null || value.equals(CHANGED)) { misses.increment(); return null; }
        hits.increment();
        return new Entry(value.equals(NOT_IN_SHOP) ? null : json.readValue(value, Book.class));
    }

    /** Never replaces a value. An old answer that arrives late cannot win. */
    void put(String isbn, Book book) {
        var time = book == null ? Duration.ofMinutes(1)
            : Duration.ofSeconds(600 + ThreadLocalRandom.current().nextInt(120));
        try {
            redis.opsForValue().setIfAbsent("book:" + isbn,
                book == null ? NOT_IN_SHOP : json.writeValueAsString(book), time);
        } catch (DataAccessException e) {
            log.warn("The cache did not take a book: {}", e.getMessage());
        }
    }

    /** Runs after the commit. For five seconds, nobody can write an old price into the cache. */
    @TransactionalEventListener(fallbackExecution = true)
    void on(BookChanged event) {
        try {
            redis.opsForValue().set("book:" + event.isbn(), CHANGED, Duration.ofSeconds(5));
        } catch (DataAccessException e) {
            log.error("Perhaps an old price for {} stays: {}", event.isbn(), e.getMessage());
        }
    }
}
