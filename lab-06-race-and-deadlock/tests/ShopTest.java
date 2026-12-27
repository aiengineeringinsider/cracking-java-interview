package lab06;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;
import org.junit.jupiter.api.Test;

class ShopTest {
    @Test void oneBuyerGetsTheSeats() {
        var shop = new Shop(5);
        assertTrue(shop.reserve(3));
        assertFalse(shop.reserve(3));
        assertEquals(2, shop.free());
    }

    @Test void sellsEachSeatOneTime() {
        var shop = new Shop(50);
        var sold = new LongAdder();
        var start = new CountDownLatch(1);
        try (var buyers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 200; i++) buyers.submit(() -> {
                start.await();                        // All buyers come at the same time
                if (shop.reserve(1)) sold.increment();
                return null;
            });
            start.countDown();
        }
        assertEquals(50, sold.sum(), "seats sold");
        assertEquals(0, shop.free(), "seats free");
    }
}
