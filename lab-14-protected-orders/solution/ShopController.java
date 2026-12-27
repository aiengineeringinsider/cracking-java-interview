package lab14;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
class ShopController {
    private final Orders orders;

    ShopController(Orders orders) { this.orders = orders; }

    @GetMapping("/books")
    List<String> books() { return List.of("Dune", "Emma"); }

    @GetMapping("/admin/orders")
    List<Order> all() { return orders.all(); }

    /** Somebody added this address last week and forgot a rule for it. */
    @GetMapping("/debug/orders")
    List<Order> debug() { return orders.all(); }
}
