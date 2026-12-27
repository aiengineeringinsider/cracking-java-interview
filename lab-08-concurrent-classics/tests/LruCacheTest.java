package lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;

@Timeout(20)
class LruCacheTest {
    @Test void removesTheEntryThatNobodyUsed() {
        var cache = new LruCache<String, Integer>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(1, cache.get("a"));
        cache.put("c", 3);
        assertNull(cache.get("b"));
        assertEquals(1, cache.get("a"));
        assertEquals(3, cache.get("c"));
    }

    @Test void aNewValueIsAlsoAUse() {
        var cache = new LruCache<String, Integer>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("a", 9);
        cache.put("c", 3);
        assertEquals(9, cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals(2, cache.size());
    }

    @Test void worksWithALimitOfOne() {
        var cache = new LruCache<String, Integer>(1);
        cache.put("a", 1);
        cache.put("b", 2);
        assertNull(cache.get("a"));
        assertEquals(2, cache.get("b"));
    }

    @Test void agreesWithLinkedHashMapAfterRandomWork() {
        var expected = new LinkedHashMap<Integer, Integer>(16, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) { return size() > 50; }
        };
        var cache = new LruCache<Integer, Integer>(50);
        var random = new Random(3);
        for (int i = 0; i < 100_000; i++) {
            int key = random.nextInt(120);
            if (random.nextBoolean()) { expected.put(key, i); cache.put(key, i); }
            else assertEquals(expected.get(key), cache.get(key), "step " + i);
        }
        assertEquals(expected.size(), cache.size());
    }

    @Test void survivesManyThreads() throws Exception {
        var cache = new LruCache<Integer, Integer>(100);
        try (var pool = Executors.newFixedThreadPool(8)) {
            var tasks = new ArrayList<Future<?>>();
            for (int t = 0; t < 8; t++) {
                var random = new Random(t);
                tasks.add(pool.submit(() -> {
                    for (int i = 0; i < 100_000; i++) {
                        int key = random.nextInt(300);
                        if (i % 3 == 0) cache.put(key, key * 2);
                        Integer value = cache.get(key);
                        assertTrue(value == null || value == key * 2, "a wrong value");
                        assertTrue(cache.size() <= 100, "too many entries");
                    }
                }));
            }
            for (var task : tasks) task.get();
        }
    }
}
