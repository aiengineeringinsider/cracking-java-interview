package lab14;

import java.net.URI;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
class OrderController {
    private final Orders orders;

    OrderController(Orders orders) { this.orders = orders; }

    @PostMapping
    ResponseEntity<Order> place(@RequestBody NewOrder wanted, Principal user) {
        var order = orders.add(user.getName(), wanted.isbn());     // The name is from the token
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    /** TODO: the UUID is difficult to guess. This is not a protection. */
    @GetMapping("/{id}")
    ResponseEntity<Order> one(@PathVariable UUID id) {
        return ResponseEntity.of(orders.find(id));
    }
}
