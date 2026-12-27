package lab10;

import java.util.TreeSet;

/** One elevator. It keeps its direction while somebody waits there, and only then it turns. */
public final class Elevator {
    public enum Direction { UP, DOWN, IDLE }

    private final TreeSet<Integer> stops = new TreeSet<>();
    private final int highest;
    private int floor = 0;
    private Direction direction = Direction.IDLE;

    public Elevator(int highest) { this.highest = highest; }

    /** A button in the elevator or on a floor. */
    public synchronized void request(int stop) {
        if (stop < 0 || stop > highest) throw new IllegalArgumentException("no floor " + stop);
        stops.add(stop);
    }

    /** One unit of time: open the door here, or move by one floor. True if the door opened. */
    public synchronized boolean step() {
        if (stops.remove(floor)) return true;
        direction = next();
        floor += switch (direction) { case UP -> 1; case DOWN -> -1; case IDLE -> 0; };
        return false;
    }

    private Direction next() {
        boolean above = stops.higher(floor) != null, below = stops.lower(floor) != null;
        return switch (direction) {
            case DOWN -> below ? Direction.DOWN : above ? Direction.UP : Direction.IDLE;
            case UP, IDLE -> above ? Direction.UP : below ? Direction.DOWN : Direction.IDLE;
        };
    }

    public synchronized int floor() { return floor; }

    public synchronized Direction direction() { return direction; }
}
