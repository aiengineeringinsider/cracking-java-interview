long millis(ExecutorService pool) {
    long start = System.nanoTime();
    try (pool) {
        for (int i = 0; i < 10_000; i++)
            pool.submit(() -> { Thread.sleep(100); return null; });
    }
    return (System.nanoTime() - start) / 1_000_000;
}

void main() {
    long virtual = millis(Executors.newVirtualThreadPerTaskExecutor());
    long platform = millis(Executors.newFixedThreadPool(200));
    IO.println("virtual threads: less than 2 s = " + (virtual < 2_000));
    // => virtual threads: less than 2 s = true
    IO.println("200 platform threads: 5 s or more = " + (platform >= 5_000));
    // => 200 platform threads: 5 s or more = true
}
