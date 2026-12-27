package lab08;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Timeout(value = 20, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class BoundedQueueTest {
    static Stream<BoundedQueue<Integer>> queues() {
        return Stream.of(new MonitorQueue<>(2), new ConditionQueue<>(2));
    }

    private static Thread start(Callable<?> work) {
        return Thread.ofPlatform().daemon().start(() -> {
            try { work.call(); } catch (Exception e) { /* The test looks at the results */ }
        });
    }

    private static void untilItWaits(Thread thread) throws InterruptedException {
        while (thread.getState() != Thread.State.WAITING) {
            assertTrue(thread.isAlive(), "the thread ended and did not wait");
            Thread.sleep(1);
        }
    }

    @ParameterizedTest @MethodSource("queues")
    void keepsTheOrder(BoundedQueue<Integer> queue) throws InterruptedException {
        queue.put(1);
        queue.put(2);
        assertEquals(2, queue.size());
        assertEquals(1, queue.take());
        assertEquals(2, queue.take());
    }

    @ParameterizedTest @MethodSource("queues")
    void aProducerWaitsWhileTheQueueIsFull(BoundedQueue<Integer> queue) throws InterruptedException {
        queue.put(1);
        queue.put(2);
        var producer = start(() -> { queue.put(3); return null; });
        untilItWaits(producer);
        assertEquals(1, queue.take());
        producer.join();
        assertEquals(2, queue.take());
        assertEquals(3, queue.take());
    }

    @ParameterizedTest @MethodSource("queues")
    void oneItemIsForOneConsumer(BoundedQueue<Integer> queue) throws InterruptedException {
        var results = new LinkedBlockingQueue<Object>();
        Callable<Boolean> consumer = () -> {
            try { return results.add(queue.take()); } catch (RuntimeException e) { return results.add(e); }
        };
        var one = start(consumer);
        var two = start(consumer);
        untilItWaits(one);
        untilItWaits(two);
        queue.put(7);
        assertEquals(7, results.take());
        assertNull(results.poll(200, TimeUnit.MILLISECONDS), "the second consumer must wait");
        queue.put(8);
        assertEquals(8, results.take());
    }

    @ParameterizedTest @MethodSource("queues")
    void anInterruptEndsTheWait(BoundedQueue<Integer> queue) throws InterruptedException {
        var stopped = new CountDownLatch(1);
        var consumer = start(() -> {
            try { return queue.take(); } catch (InterruptedException e) { stopped.countDown(); return null; }
        });
        untilItWaits(consumer);
        consumer.interrupt();
        assertTrue(stopped.await(5, TimeUnit.SECONDS));
    }

    @ParameterizedTest @MethodSource("queues")
    void eachItemArrivesOneTime(BoundedQueue<Integer> queue) throws InterruptedException {
        int threads = 4, items = 5_000;
        var seen = new AtomicIntegerArray(threads * items);
        var all = new ArrayList<Thread>();
        for (int t = 0; t < threads; t++) {
            int first = t * items;
            all.add(start(() -> { for (int i = 0; i < items; i++) queue.put(first + i); return null; }));
            all.add(start(() -> { for (int i = 0; i < items; i++) seen.incrementAndGet(queue.take()); return null; }));
        }
        for (var thread : all) thread.join();
        for (int i = 0; i < seen.length(); i++) assertEquals(1, seen.get(i), "item " + i);
        assertEquals(0, queue.size());
    }
}
