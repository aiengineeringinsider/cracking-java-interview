package lab08;

/** A bounded queue with one lock and two conditions. */
public final class ConditionQueue<T> implements BoundedQueue<T> {
    private final int limit;

    public ConditionQueue(int limit) { this.limit = limit; }

    @Override public void put(T item) throws InterruptedException {
        throw new UnsupportedOperationException("TODO: put");
    }

    @Override public T take() throws InterruptedException {
        throw new UnsupportedOperationException("TODO: take");
    }

    @Override public int size() { throw new UnsupportedOperationException("TODO: size"); }
}
