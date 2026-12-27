final ConcurrentHashMap<String, CompletableFuture<String>> cache = new ConcurrentHashMap<>();

String get(String key) {
    var mine = new CompletableFuture<String>();
    var first = cache.putIfAbsent(key, mine);
    if (first != null) return first.join();            // A different thread loads it
    try {
        mine.complete(load(key));
    } catch (Exception e) {
        cache.remove(key, mine);                       // Do not save the failure
        mine.completeExceptionally(e);
    }
    return mine.join();
}

final AtomicInteger loads = new AtomicInteger();

String load(String key) throws InterruptedException {
    loads.incrementAndGet();
    Thread.sleep(50);                                  // A slow query
    return key.toUpperCase();
}

void main() {
    var answers = ConcurrentHashMap.<String>newKeySet();
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
        for (int i = 0; i < 1_000; i++) pool.submit(() -> answers.add(get("java")));
    }
    IO.println(answers + ", loads: " + loads.get());   // => [JAVA], loads: 1
}
