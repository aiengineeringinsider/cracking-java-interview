package lab08;

/** A queue with a limit. It makes a thread wait, and it never loses an item. */
public interface BoundedQueue<T> {
    /** Waits while the queue is full. */
    void put(T item) throws InterruptedException;

    /** Waits while the queue is empty. */
    T take() throws InterruptedException;

    int size();
}
