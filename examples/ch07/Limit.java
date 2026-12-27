void main() {
    var permits = new Semaphore(20);                   // The database has 20 connections
    var now = new AtomicInteger();
    var most = new AtomicInteger();
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
        for (int i = 0; i < 1_000; i++) pool.submit(() -> {
            permits.acquire();
            try {
                most.accumulateAndGet(now.incrementAndGet(), Math::max);
                Thread.sleep(5);                       // The query
            } finally {
                now.decrementAndGet();
                permits.release();
            }
            return null;
        });
    }
    IO.println("at the same time: " + most.get());     // => at the same time: 20
}
