int plain = 0;
int guarded = 0;
final Object lock = new Object();
final AtomicInteger atomic = new AtomicInteger();

void main() throws InterruptedException {
    var threads = new ArrayList<Thread>();
    for (int t = 0; t < 4; t++) threads.add(Thread.ofPlatform().start(() -> {
        for (int i = 0; i < 1_000_000; i++) {
            plain++;                                  // Read, add, write
            synchronized (lock) { guarded++; }
            atomic.incrementAndGet();
        }
    }));
    for (var thread : threads) thread.join();
    IO.println(plain < 4_000_000);                    // => true
    IO.println(guarded);                              // => 4000000
    IO.println(atomic.get());                         // => 4000000
}
