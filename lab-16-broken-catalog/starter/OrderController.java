package lab16;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

@RestController
class OrderController {
    private final SafeCatalog catalog;
    private final List<Order> orders = new CopyOnWriteArrayList<>();

    OrderController(SafeCatalog catalog) { this.catalog = catalog; }

    @PostMapping("/orders/{isbn}") @ResponseStatus(HttpStatus.CREATED)
    Order place(@PathVariable String isbn) {
        Price price = catalog.price(isbn);
        Order order = new Order(isbn, price.cents(), price.from());
        orders.add(order);
        return order;
    }

    @PostMapping("/reservations/{isbn}") @ResponseStatus(HttpStatus.CREATED)
    void reserve(@PathVariable String isbn) { catalog.reserve(isbn); }

    /** This page does not need the catalog. It must always be fast. */
    @GetMapping("/orders/count")
    int count() { return orders.size(); }

    @ExceptionHandler
    ResponseEntity<ProblemDetail> noPrice(NoPriceException e) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        return ResponseEntity.status(503).header("Retry-After", "10").body(problem);
    }

    @ExceptionHandler
    ResponseEntity<Void> unknownBook(HttpClientErrorException.NotFound e) {
        return ResponseEntity.notFound().build();
    }
}
