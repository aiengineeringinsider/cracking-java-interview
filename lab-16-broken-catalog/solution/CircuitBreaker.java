package lab16;

import java.time.*;
import java.util.*;
import java.util.function.*;

/** CLOSED: calls go through. OPEN: no call. HALF_OPEN: one call decides. */
class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }
    static class OpenException extends RuntimeException {}

    private final int size, limit;
    private final Duration pause;
    private final Clock clock;
    private final Deque<Boolean> last = new ArrayDeque<>();      // true is a failure
    private State state = State.CLOSED;
    private Instant opened;

    /** Opens if the last {size} calls have {limit} failures, and stays open for {pause}. */
    CircuitBreaker(int size, int limit, Duration pause, Clock clock) {
        this.size = size;
        this.limit = limit;
        this.pause = pause;
        this.clock = clock;
    }

    <T> T call(Supplier<T> work, Predicate<Throwable> isFailure) {
        State entered = enter();
        boolean failed = true;                                   // Also true for an Error
        try {
            T result = work.get();
            failed = false;
            return result;
        } catch (RuntimeException e) {
            failed = isFailure.test(e);
            throw e;
        } finally {
            leave(entered, failed);
        }
    }

    synchronized State state() { return state; }

    private synchronized State enter() {
        if (state == State.OPEN && !clock.instant().isBefore(opened.plus(pause)))
            return state = State.HALF_OPEN;                      // This call is the test
        if (state != State.CLOSED) throw new OpenException();
        return state;
    }

    private synchronized void leave(State entered, boolean failed) {
        if (entered == State.HALF_OPEN) {                        // The test call decides
            last.clear();
            if (failed) open(); else state = State.CLOSED;
        } else if (state == State.CLOSED) {                      // Late answers do not count
            last.addLast(failed);
            if (last.size() > size) last.removeFirst();
            if (Collections.frequency(last, true) >= limit) open();
        }
    }

    private void open() {
        state = State.OPEN;
        opened = clock.instant();
    }
}
