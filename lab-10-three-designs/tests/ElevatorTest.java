package lab10;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;

class ElevatorTest {
    private final Elevator elevator = new Elevator(10);

    /** The floors where the door opened. */
    private List<Integer> run(int steps) {
        var doors = new ArrayList<Integer>();
        for (int i = 0; i < steps; i++) if (elevator.step()) doors.add(elevator.floor());
        return doors;
    }

    @Test void stopsOnTheWayAndNotInTheOrderOfTheButtons() {
        for (int floor : new int[] {7, 2, 5}) elevator.request(floor);
        assertEquals(List.of(2, 5, 7), run(20));
        assertEquals(Elevator.Direction.IDLE, elevator.direction());
    }

    @Test void finishesOneDirectionBeforeItTurns() {
        elevator.request(6);
        assertEquals(List.of(), run(4));
        elevator.request(1);                          // Below: this person waits
        elevator.request(8);                          // Above: on the way
        assertEquals(List.of(6, 8, 1), run(30));
    }

    @Test void needsOneStepForEachFloorAndOneForTheDoor() {
        elevator.request(3);
        assertEquals(List.of(), run(3));
        assertEquals(List.of(3), run(1));
    }

    @Test void opensTheDoorImmediatelyOnTheSameFloor() {
        elevator.request(0);
        assertTrue(elevator.step());
        assertFalse(elevator.step());
        assertEquals(0, elevator.floor());
    }

    @Test void refusesAFloorThatDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> elevator.request(11));
        assertThrows(IllegalArgumentException.class, () -> elevator.request(-1));
    }
}
