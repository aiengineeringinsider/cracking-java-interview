package lab10;

import java.time.*;
import java.util.*;

/** Gives each vehicle the smallest spot that fits, and then the nearest one. */
public final class ParkingLot {
    public enum Size { MOTORCYCLE, CAR, TRUCK }                       // From small to large
    public record Vehicle(String plate, Size size, boolean charge) {}

    public record Spot(int floor, int number, Size size, boolean charger) {
        /** The only place that knows who can park where. */
        boolean fits(Vehicle v) {
            return size.compareTo(v.size()) >= 0 && charger == v.charge();
        }
    }
    public record Ticket(Vehicle vehicle, Spot spot, Instant start) {}

    /** The price is a decision of the business, thus it comes from outside. */
    public interface PricePolicy { long cents(Vehicle vehicle, Duration time); }

    private final TreeSet<Spot> free = new TreeSet<>(Comparator.comparing(Spot::size)
        .thenComparing(Spot::floor).thenComparing(Spot::number));
    private final Map<String, Ticket> tickets = new HashMap<>();      // By plate
    private final PricePolicy prices;
    private final Clock clock;

    public ParkingLot(Collection<Spot> spots, PricePolicy prices, Clock clock) {
        this.free.addAll(spots);
        this.prices = prices;
        this.clock = clock;
    }

    /** A ticket, or empty if no free spot fits. */
    public synchronized Optional<Ticket> enter(Vehicle vehicle) {
        if (tickets.containsKey(vehicle.plate()))
            throw new IllegalStateException(vehicle.plate() + " is already inside");
        var spot = free.stream().filter(s -> s.fits(vehicle)).findFirst();
        spot.ifPresent(s -> {
            free.remove(s);
            tickets.put(vehicle.plate(), new Ticket(vehicle, s, clock.instant()));
        });
        return Optional.ofNullable(tickets.get(vehicle.plate()));
    }

    /** Makes the spot free and returns the price. */
    public synchronized long leave(String plate) {
        var ticket = tickets.remove(plate);
        if (ticket == null) throw new IllegalArgumentException(plate + " is not inside");
        free.add(ticket.spot());
        return prices.cents(ticket.vehicle(), Duration.between(ticket.start(), clock.instant()));
    }

    /** A price for each hour that started, at least for one. */
    public record Hourly(Map<Size, Long> cents) implements PricePolicy {
        @Override public long cents(Vehicle vehicle, Duration time) {
            long hours = Math.max(1, time.plusHours(1).minusNanos(1).toHours());
            return hours * cents.get(vehicle.size());
        }
    }
}
