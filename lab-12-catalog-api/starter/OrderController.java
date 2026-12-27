package lab12;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
class OrderController {
    private final Map<UUID, Order> orders = new ConcurrentHashMap<>();
    private final Catalog catalog;

    OrderController(Catalog catalog, Idempotency idempotency) { this.catalog = catalog; }

    /** TODO: a retry with the same header Idempotency-Key must not place a second order. */
    @PostMapping
    ResponseEntity<Order> place(@RequestBody NewOrder wanted) {
        long cents = catalog.get(wanted.isbn()).cents() * wanted.quantity();
        var order = new Order(UUID.randomUUID(), wanted.isbn(), wanted.quantity(), cents);
        orders.put(order.id(), order);
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    @GetMapping
    Collection<Order> all() { return orders.values(); }
}
