package lab10;

import java.time.*;
import java.util.*;

/** Gives each vehicle the smallest spot that fits, and then the nearest one. */
public final class ParkingLot {
    public enum Size { MOTORCYCLE, CAR, TRUCK }                       // From small to large

    public record Vehicle(String plate, Size size, boolean charge) {}

    public record Spot(int floor, int number, Size size, boolean charger) {}

    public record Ticket(Vehicle vehicle, Spot spot, Instant start) {}

    /** The price is a decision of the business, thus it comes from outside. */
    public interface PricePolicy { long cents(Vehicle vehicle, Duration time); }

    public ParkingLot(Collection<Spot> spots, PricePolicy prices, Clock clock) {}

    /** A ticket, or empty if no free spot fits. */
    public Optional<Ticket> enter(Vehicle vehicle) {
        throw new UnsupportedOperationException("TODO: enter");
    }

    /** Makes the spot free and returns the price. */
    public long leave(String plate) { throw new UnsupportedOperationException("TODO: leave"); }

    /** A price for each hour that started, at least for one. */
    public record Hourly(Map<Size, Long> cents) implements PricePolicy {
        @Override public long cents(Vehicle vehicle, Duration time) {
            throw new UnsupportedOperationException("TODO: cents");
        }
    }
}
