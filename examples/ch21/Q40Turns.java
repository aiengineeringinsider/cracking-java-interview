// java examples/ch21/Q40Turns.java
void main() throws InterruptedException {
    Semaphore odd = new Semaphore(1), even = new Semaphore(0);
    var text = new StringBuffer();
    Thread one = Thread.ofPlatform().start(() -> print(1, odd, even, text));
    Thread two = Thread.ofPlatform().start(() -> print(2, even, odd, text));
    one.join();
    two.join();
    IO.println(text);                                        // => 1 2 3 4 5 6 7 8 9 10
}

/** Waits for its turn, writes one number, and gives the turn to the other thread. */
void print(int first, Semaphore mine, Semaphore other, StringBuffer text) {
    for (int n = first; n <= 10; n += 2) {
        mine.acquireUninterruptibly();
        text.append(n).append(' ');
        other.release();
    }
}
