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

    /** TODO: whose order is this? */
    Optional<Order> find(UUID id) { return Optional.ofNullable(orders.get(id)); }

    List<Order> all() { return List.copyOf(orders.values()); }
}
