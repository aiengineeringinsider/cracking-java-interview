package lab18;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class Catalog {
    private final BookTable table;
    private final BookCache cache;

    Catalog(BookTable table, BookCache cache) {
        this.table = table;
        this.cache = cache;
    }

    Optional<Book> find(String isbn) {
        Book known = cache.get(isbn);
        if (known != null) return Optional.of(known);
        var book = table.find(isbn);
        book.ifPresent(b -> cache.put(isbn, b));
        return book;
    }

    @Transactional
    public void changePrice(String isbn, long cents) {
        table.setPrice(isbn, cents);
        cache.remove(isbn);
    }

    @Transactional
    public void add(Book book) { table.add(book); }
}
