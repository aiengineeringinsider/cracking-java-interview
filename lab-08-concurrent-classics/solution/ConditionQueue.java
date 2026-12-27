package lab08;

import java.util.*;
import java.util.concurrent.locks.*;

/** A bounded queue with one lock and two waiting rooms. */
public final class ConditionQueue<T> implements BoundedQueue<T> {
    private final Queue<T> items = new ArrayDeque<>();
    private final int limit;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public ConditionQueue(int limit) { this.limit = limit; }

    @Override public void put(T item) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.size() == limit) notFull.await();
            items.add(item);
            notEmpty.signal();                        // One new item: wake one consumer
        } finally {
            lock.unlock();
        }
    }

    @Override public T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.isEmpty()) notEmpty.await();
            T item = items.remove();
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

    @Override public int size() {
        lock.lock();
        try { return items.size(); } finally { lock.unlock(); }
    }
}
