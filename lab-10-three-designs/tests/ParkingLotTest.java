package lab10;

import static lab10.ParkingLot.Size.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import lab10.ParkingLot.*;
import org.junit.jupiter.api.Test;

class ParkingLotTest {
    /** A clock that the test moves. */
    private static class TestClock extends Clock {
        Instant now = Instant.parse("2027-01-01T08:00:00Z");
        @Override public Instant instant() { return now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
    }

    private final TestClock clock = new TestClock();
    private final PricePolicy prices = new Hourly(Map.of(MOTORCYCLE, 100L, CAR, 300L, TRUCK, 900L));
    private final Spot car1 = new Spot(1, 1, CAR, false), car2 = new Spot(1, 2, CAR, false),
        truck = new Spot(0, 9, TRUCK, false), charger = new Spot(0, 1, CAR, true);
    private final ParkingLot lot = new ParkingLot(List.of(truck, car2, charger, car1), prices, clock);

    private static Vehicle vehicle(String plate, Size size) { return new Vehicle(plate, size, false); }

    @Test void givesTheSmallestAndThenTheNearestSpot() {
        assertEquals(car1, lot.enter(vehicle("A", CAR)).orElseThrow().spot());
        assertEquals(car2, lot.enter(vehicle("B", MOTORCYCLE)).orElseThrow().spot());
        assertEquals(truck, lot.enter(vehicle("C", CAR)).orElseThrow().spot());
        assertEquals(Optional.empty(), lot.enter(vehicle("D", CAR)));
    }

    @Test void aTruckNeedsATruckSpot() {
        assertEquals(truck, lot.enter(vehicle("T1", TRUCK)).orElseThrow().spot());
        assertEquals(Optional.empty(), lot.enter(vehicle("T2", TRUCK)));
    }

    @Test void aSpotIsFreeAgainAfterTheVehicleLeaves() {
        lot.enter(vehicle("A", CAR));
        lot.leave("A");
        assertEquals(car1, lot.enter(vehicle("B", CAR)).orElseThrow().spot());
    }

    @Test void eachStartedHourCosts() {
        for (var time : Map.of(0, 300L, 60, 300L, 61, 600L, 180, 900L).entrySet()) {
            lot.enter(vehicle("A", CAR));
            clock.now = clock.now.plus(Duration.ofMinutes(time.getKey()));
            assertEquals(time.getValue(), lot.leave("A"), time.getKey() + " minutes");
        }
    }

    @Test void refusesAPlateThatIsInsideOrUnknown() {
        lot.enter(vehicle("A", CAR));
        assertThrows(IllegalStateException.class, () -> lot.enter(vehicle("A", CAR)));
        assertThrows(IllegalArgumentException.class, () -> lot.leave("B"));
    }

    @Test void onlyAVehicleThatChargesGetsACharger() {
        assertEquals(charger, lot.enter(new Vehicle("E1", CAR, true)).orElseThrow().spot());
        assertEquals(Optional.empty(), lot.enter(new Vehicle("E2", CAR, true)));
    }

    @Test void manyGatesNeverGiveOneSpotTwoTimes() {
        var spots = new ArrayList<Spot>();
        for (int i = 0; i < 100; i++) spots.add(new Spot(i / 20, i % 20, CAR, false));
        var big = new ParkingLot(spots, prices, clock);
        var given = new ConcurrentLinkedQueue<Spot>();
        try (var gates = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 500; i++) {
                var car = vehicle("car-" + i, CAR);
                gates.submit(() -> big.enter(car).ifPresent(ticket -> given.add(ticket.spot())));
            }
        }
        assertEquals(100, given.size());
        assertEquals(100, new HashSet<>(given).size(), "different spots");
    }
}
