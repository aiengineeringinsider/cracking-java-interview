void main() throws InterruptedException {
    var lock = new ReentrantLock();
    lock.lock();
    try {
        var other = Thread.ofPlatform().start(() -> {
            try {
                if (lock.tryLock(100, TimeUnit.MILLISECONDS)) lock.unlock();
                else IO.println("busy: do other work");   // => busy: do other work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        other.join();
        lock.lock();                              // The owner can lock again
        IO.println(lock.getHoldCount());          // => 2
        lock.unlock();
    } finally {
        lock.unlock();
    }
}
