package lab15.orders;

import io.micrometer.core.instrument.MeterRegistry;
import java.util.UUID;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;

@RestController
class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final CatalogClient catalog;
    private final MeterRegistry meters;

    OrderController(CatalogClient catalog, MeterRegistry meters) {
        this.catalog = catalog;
        this.meters = meters;
    }

    @PostMapping("/orders/{isbn}")
    Order place(@PathVariable String isbn) {
        var order = new Order(UUID.randomUUID(), isbn, catalog.book(isbn).cents());
        log.info("Placed order {}", order.id());                        // The ID is for the log
        meters.counter("orders", "result", "placed").increment();       // A tag has few values
        return order;
    }

    @ExceptionHandler
    ProblemDetail noCatalog(ResourceAccessException e) {
        meters.counter("orders", "result", "no_catalog").increment();
        log.warn("The catalog does not answer: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Try again");
    }
}
