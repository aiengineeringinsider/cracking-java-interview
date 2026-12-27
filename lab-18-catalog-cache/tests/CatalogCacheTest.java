package lab18;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;

/** The spy is the real table. It only counts, or it waits when a test needs a slow query. */
@SpringBootTest(classes = CatalogApp.class, properties = "logging.level.lab18=off")
@Import(Containers.class)
class CatalogCacheTest {
    @Autowired Catalog catalog;
    @Autowired BookCache cache;
    @Autowired StringRedisTemplate keys;
    @Autowired GenericContainer<?> redis;
    @Autowired TransactionTemplate transaction;
    @MockitoSpyBean BookTable table;

    private long price(String isbn) { return catalog.find(isbn).orElseThrow().cents(); }

    @Test void theSecondReadIsFromTheCache() {
        assertThat(price("book-1")).isEqualTo(501);
        assertThat(price("book-1")).isEqualTo(501);
        verify(table, times(1)).find("book-1");
    }

    @Test void aNewPriceIsVisibleAtOnce() {
        price("book-2");
        catalog.changePrice("book-2", 2);
        assertThat(price("book-2")).isEqualTo(2);
    }

    @Test void aReaderBeforeTheCommitDoesNoHarm() {
        price("book-3");
        transaction.executeWithoutResult(status -> {
            catalog.changePrice("book-3", 3);
            CompletableFuture.supplyAsync(() -> price("book-3")).join();    // Another customer
        });
        assertThat(price("book-3")).isEqualTo(3);
    }

    @Test void aLateReaderDoesNoHarm() throws Exception {
        var hasOldPrice = new CountDownLatch(1);
        var changed = new CountDownLatch(1);
        doAnswer(call -> {
            var old = call.callRealMethod();
            hasOldPrice.countDown();
            changed.await();                                    // The network is slow today
            return old;
        }).when(table).find("book-4");
        var slow = CompletableFuture.supplyAsync(() -> price("book-4"));
        hasOldPrice.await();
        catalog.changePrice("book-4", 4);
        changed.countDown();
        slow.join();
        assertThat(price("book-4")).isEqualTo(4);
    }

    @Test void aHundredReadersMakeOneQuery() {
        doAnswer(call -> { Thread.sleep(500); return call.callRealMethod(); }).when(table).find("book-5");
        try (var customers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) customers.submit(() -> price("book-5"));
        }
        verify(table, times(1)).find("book-5");
    }

    @Test void aBookThatDoesNotExistIsAnAnswerToo() {
        for (int i = 0; i < 10; i++) assertThat(catalog.find("emma")).isEmpty();
        verify(table, times(1)).find("emma");
        catalog.add(new Book("emma", "Emma", 899));
        assertThat(price("emma")).isEqualTo(899);
    }

    @Test void theKeysDoNotEndTogether() {
        for (int i = 100; i < 200; i++) price("book-" + i);
        var seconds = new TreeSet<Long>();
        for (int i = 100; i < 200; i++) seconds.add(keys.getExpire("book:book-" + i));
        assertThat(seconds.last() - seconds.first()).as("seconds between the first and the last").isGreaterThan(60);
    }

    @Test void theShopWorksWithoutTheCache() {
        price("book-6");
        var docker = DockerClientFactory.lazyClient();
        docker.pauseContainerCmd(redis.getContainerId()).exec();        // It accepts, but it never answers
        try {
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> assertThat(price("book-6")).isEqualTo(506));
        } finally {
            docker.unpauseContainerCmd(redis.getContainerId()).exec();
        }
    }

    /** 20,000 customers. Few books are popular, as in a real shop. */
    @Test void theHitRateIsGood() {
        var random = new Random(42);
        keys.execute((RedisConnection connection) -> { connection.serverCommands().flushDb(); return true; });
        cache.hits.reset();
        cache.misses.reset();
        for (int i = 0; i < 20_000; i++)
            price("book-" + (int) Math.pow(5000, random.nextDouble()));
        double rate = cache.hits.sum() / 20_000.0;
        System.out.printf(Locale.ROOT, "Hit rate: %.1f percent%n", 100 * rate);
        assertThat(rate).isGreaterThan(0.8);
    }
}
