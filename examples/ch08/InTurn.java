void main() throws InterruptedException {
    int count = 3, last = 9;
    var turns = new ArrayList<Semaphore>();
    for (int i = 0; i < count; i++) turns.add(new Semaphore(i == 0 ? 1 : 0));

    var threads = new ArrayList<Thread>();
    for (int i = 0; i < count; i++) {
        var mine = turns.get(i);
        var next = turns.get((i + 1) % count);
        int first = i + 1;
        threads.add(Thread.ofPlatform().start(() -> {
            for (int n = first; n <= last; n += count) {
                mine.acquireUninterruptibly();         // Wait for my turn
                IO.print(n + " ");
                next.release();                        // Now it is your turn
            }
        }));
    }
    for (var thread : threads) thread.join();
    // => 1 2 3 4 5 6 7 8 9
}
