package lab16;

import java.time.*;
import java.util.function.*;

/** CLOSED: calls go through. OPEN: no call. HALF_OPEN: one call decides. */
class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }
    static class OpenException extends RuntimeException {}

    private State state = State.CLOSED;

    /** Opens if the last {size} calls have {limit} failures, and stays open for {pause}. */
    CircuitBreaker(int size, int limit, Duration pause, Clock clock) {
        // TODO keep the values
    }

    <T> T call(Supplier<T> work, Predicate<Throwable> isFailure) {
        // TODO throw an OpenException if the breaker is open, and count the failures
        return work.get();
    }

    synchronized State state() { return state; }
}
