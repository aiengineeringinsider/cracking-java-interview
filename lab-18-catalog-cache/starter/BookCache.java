package lab18;

import java.time.Duration;
import java.util.concurrent.atomic.LongAdder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Books in Redis. */
@Component
class BookCache {
    private final StringRedisTemplate redis;
    private final JsonMapper json;
    final LongAdder hits = new LongAdder(), misses = new LongAdder();

    BookCache(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    /** Returns null if the cache does not know. */
    Book get(String isbn) {
        String value = redis.opsForValue().get("book:" + isbn);
        if (value == null) { misses.increment(); return null; }
        hits.increment();
        return json.readValue(value, Book.class);
    }

    void put(String isbn, Book book) {
        redis.opsForValue().set("book:" + isbn, json.writeValueAsString(book), Duration.ofMinutes(10));
    }

    void remove(String isbn) { redis.delete("book:" + isbn); }
}
