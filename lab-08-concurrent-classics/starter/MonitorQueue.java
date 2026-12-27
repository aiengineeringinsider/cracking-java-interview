package lab08;

/** A bounded queue with synchronized, wait, and notifyAll. */
public final class MonitorQueue<T> implements BoundedQueue<T> {
    private final int limit;

    public MonitorQueue(int limit) { this.limit = limit; }

    @Override public void put(T item) throws InterruptedException {
        throw new UnsupportedOperationException("TODO: put");
    }

    @Override public T take() throws InterruptedException {
        throw new UnsupportedOperationException("TODO: take");
    }

    @Override public int size() { throw new UnsupportedOperationException("TODO: size"); }
}
