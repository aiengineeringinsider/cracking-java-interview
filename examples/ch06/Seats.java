final AtomicInteger free = new AtomicInteger(500);

boolean reserve() {
    while (true) {
        int now = free.get();
        if (now == 0) return false;
        if (free.compareAndSet(now, now - 1)) return true;   // Else: try again
    }
}

void main() throws InterruptedException {
    var sold = new LongAdder();
    var buyers = new ArrayList<Thread>();
    for (int i = 0; i < 800; i++)
        buyers.add(Thread.startVirtualThread(() -> { if (reserve()) sold.increment(); }));
    for (var buyer : buyers) buyer.join();
    IO.println(sold.sum() + " sold, " + free.get() + " free");   // => 500 sold, 0 free
}
