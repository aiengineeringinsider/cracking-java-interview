package lab10;

/** One elevator. It keeps its direction while somebody waits there, and only then it turns. */
public final class Elevator {
    public enum Direction { UP, DOWN, IDLE }

    /** The floors go from 0 to the highest one. The elevator starts on floor 0. */
    public Elevator(int highest) {}

    /** A button in the elevator or on a floor. */
    public void request(int stop) { throw new UnsupportedOperationException("TODO: request"); }

    /** One unit of time: open the door here, or move by one floor. True if the door opened. */
    public boolean step() { throw new UnsupportedOperationException("TODO: step"); }

    public int floor() { throw new UnsupportedOperationException("TODO: floor"); }

    public Direction direction() { throw new UnsupportedOperationException("TODO: direction"); }
}
