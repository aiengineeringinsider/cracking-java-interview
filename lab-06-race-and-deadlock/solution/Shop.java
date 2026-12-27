package lab06;

/** Sells seats. The check and the change are one step, because one lock guards the two. */
public final class Shop {
    private int free;

    public Shop(int seats) { free = seats; }

    /** True if the buyer got the seats. */
    public synchronized boolean reserve(int seats) {
        if (free < seats) return false;
        Pause.here();                                 // Keep this line in your solution
        free -= seats;
        return true;
    }

    public synchronized int free() { return free; }   // A read needs the lock too
}
