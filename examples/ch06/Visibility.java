boolean plain = false;
volatile boolean safe = false;

boolean stops(Runnable loop, Runnable signal) throws InterruptedException {
    var thread = Thread.ofPlatform().daemon().start(loop);
    Thread.sleep(1_500);                        // The JIT compiler optimizes the loop
    signal.run();
    thread.join(1_000);
    return !thread.isAlive();
}

void main() throws InterruptedException {
    IO.println("volatile stops: " + stops(() -> { while (!safe) { } }, () -> safe = true));
    // => volatile stops: true
    IO.println("plain stops: " + stops(() -> { while (!plain) { } }, () -> plain = true));
    // => plain stops: false
}
