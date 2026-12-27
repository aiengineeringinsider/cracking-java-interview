package lab12;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
class BookController {
    private final Catalog catalog;

    BookController(Catalog catalog) { this.catalog = catalog; }

    /** TODO: a limit from 1 to 100. */
    @GetMapping
    Page<Book> list(@RequestParam(defaultValue = "") String after,
            @RequestParam(defaultValue = "20") int limit) {
        return catalog.after(after, limit);
    }

    @GetMapping("/{isbn}")
    Book one(@PathVariable String isbn) { return catalog.get(isbn); }

    /** TODO: validation, the status 201, and the header Location. */
    @PostMapping
    Book add(@RequestBody NewBook wanted) {
        return catalog.add(
            new Book(wanted.isbn(), wanted.title(), wanted.cents(), wanted.stock()));
    }
}
