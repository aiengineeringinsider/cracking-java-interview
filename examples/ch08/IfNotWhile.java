final Queue<String> queue = new ArrayDeque<>();

synchronized String take() throws InterruptedException {
    if (queue.isEmpty()) wait();                       // Wrong: this must be "while"
    return queue.remove();
}

synchronized void put(String item) { queue.add(item); notifyAll(); }

void main() throws InterruptedException {
    var results = new ConcurrentSkipListSet<String>();
    Runnable consumer = () -> {
        try { results.add("got " + take()); }
        catch (Exception e) { results.add("error " + e.getClass().getSimpleName()); }
    };
    var one = Thread.ofPlatform().start(consumer);
    var two = Thread.ofPlatform().start(consumer);
    while (one.getState() != Thread.State.WAITING || two.getState() != Thread.State.WAITING)
        Thread.sleep(1);
    put("a book");                                     // One item for two consumers
    one.join();
    two.join();
    IO.println(results);           // => [error NoSuchElementException, got a book]
}
