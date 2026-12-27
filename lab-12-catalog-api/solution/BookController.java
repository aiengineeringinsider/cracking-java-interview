package lab12;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
class BookController {
    private final Catalog catalog;

    BookController(Catalog catalog) { this.catalog = catalog; }

    @GetMapping
    Page<Book> list(@RequestParam(defaultValue = "") String after,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return catalog.after(after, limit);
    }

    @GetMapping("/{isbn}")
    Book one(@PathVariable String isbn) { return catalog.get(isbn); }

    @PostMapping
    ResponseEntity<Book> add(@Valid @RequestBody NewBook wanted) {
        var book = catalog.add(
            new Book(wanted.isbn(), wanted.title(), wanted.cents(), wanted.stock()));
        var address = URI.create("/books/" + book.isbn());
        return ResponseEntity.created(address).body(book);     // 201 and the header Location
    }
}
