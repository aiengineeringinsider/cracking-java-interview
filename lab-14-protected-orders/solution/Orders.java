package lab14;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class Orders {
    private final Map<UUID, Order> orders = new ConcurrentHashMap<>();

    Order add(String customer, String isbn) {
        var order = new Order(UUID.randomUUID(), customer, isbn);
        orders.put(order.id(), order);
        return order;
    }

    /** The owner is a part of the question. No method finds an order without an owner. */
    Optional<Order> find(UUID id, String customer) {
        return Optional.ofNullable(orders.get(id))
            .filter(order -> order.customer().equals(customer));
    }

    List<Order> all() { return List.copyOf(orders.values()); }
}
