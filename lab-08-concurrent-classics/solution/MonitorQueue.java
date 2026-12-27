package lab08;

import java.util.*;

/** A bounded queue with synchronized, wait, and notifyAll. */
public final class MonitorQueue<T> implements BoundedQueue<T> {
    private final Queue<T> items = new ArrayDeque<>();
    private final int limit;

    public MonitorQueue(int limit) { this.limit = limit; }

    @Override public synchronized void put(T item) throws InterruptedException {
        while (items.size() == limit) wait();         // Look again after each signal
        items.add(item);
        notifyAll();                                  // Producers and consumers wait here
    }

    @Override public synchronized T take() throws InterruptedException {
        while (items.isEmpty()) wait();
        T item = items.remove();
        notifyAll();
        return item;
    }

    @Override public synchronized int size() { return items.size(); }
}
