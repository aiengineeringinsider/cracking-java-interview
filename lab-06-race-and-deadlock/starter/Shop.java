package lab06;

/** Sells seats. TODO: two buyers must never get the same seat. */
public final class Shop {
    private int free;

    public Shop(int seats) { free = seats; }

    /** True if the buyer got the seats. */
    public boolean reserve(int seats) {
        if (free < seats) return false;
        Pause.here();                                 // Keep this line in your solution
        free -= seats;
        return true;
    }

    public int free() { return free; }
}
