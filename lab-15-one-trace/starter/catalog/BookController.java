package lab15.catalog;

import org.slf4j.*;
import org.springframework.web.bind.annotation.*;

@RestController
class BookController {
    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    @GetMapping("/books/{isbn}")
    Book one(@PathVariable String isbn) {
        log.info("Read book {}", isbn);
        return new Book(isbn, "Dune", 999);
    }
}
