package lab21;

import java.util.UUID;

/** What happened to an order: "placed", "paid", or "sent". */
public record OrderEvent(UUID id, String orderId, String type, String isbn, int quantity) {
    public OrderEvent {
        if (quantity <= 0) throw new IllegalArgumentException("The quantity is " + quantity);
    }

    public static OrderEvent of(String orderId, String type, String isbn, int quantity) {
        return new OrderEvent(UUID.randomUUID(), orderId, type, isbn, quantity);
    }
}
