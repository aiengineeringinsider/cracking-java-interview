package lab12;

import jakarta.validation.Valid;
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
    private final Idempotency idempotency;

    OrderController(Catalog catalog, Idempotency idempotency) {
        this.catalog = catalog;
        this.idempotency = idempotency;
    }

    @PostMapping
    ResponseEntity<Order> place(@RequestHeader("Idempotency-Key") String key,
            @Valid @RequestBody NewOrder wanted) {
        var order = idempotency.once(key, wanted, () -> {
            long cents = catalog.get(wanted.isbn()).cents() * wanted.quantity();
            var placed = new Order(UUID.randomUUID(), wanted.isbn(), wanted.quantity(), cents);
            orders.put(placed.id(), placed);
            return placed;
        });
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    @GetMapping
    Collection<Order> all() { return orders.values(); }
}
