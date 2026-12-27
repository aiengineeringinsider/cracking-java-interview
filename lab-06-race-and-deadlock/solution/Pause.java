package lab06;

import java.util.concurrent.locks.LockSupport;

/** A switch between two threads is rare. This makes it frequent, so that a test finds the defect. */
final class Pause {
    private Pause() {}

    static void here() { LockSupport.parkNanos(200_000); }
}
