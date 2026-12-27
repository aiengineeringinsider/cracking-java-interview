package lab18;

import java.util.*;
import java.util.concurrent.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class Catalog {
    private final BookTable table;
    private final BookCache cache;
    private final ApplicationEventPublisher events;
    private final Map<String, CompletableFuture<Book>> running = new ConcurrentHashMap<>();

    Catalog(BookTable table, BookCache cache, ApplicationEventPublisher events) {
        this.table = table;
        this.cache = cache;
        this.events = events;
    }

    Optional<Book> find(String isbn) {
        var entry = cache.get(isbn);
        return Optional.ofNullable(entry != null ? entry.book() : load(isbn));
    }

    /** One query for each book at a time. The other readers wait for its result. */
    private Book load(String isbn) {
        var mine = new CompletableFuture<Book>();
        var other = running.putIfAbsent(isbn, mine);
        if (other != null) return other.join();
        try {
            Book book = table.find(isbn).orElse(null);
            cache.put(isbn, book);
            mine.complete(book);
            return book;
        } catch (RuntimeException e) {
            mine.completeExceptionally(e);
            throw e;
        } finally {
            running.remove(isbn);
        }
    }

    @Transactional
    public void changePrice(String isbn, long cents) {
        table.setPrice(isbn, cents);
        events.publishEvent(new BookChanged(isbn));
    }

    @Transactional
    public void add(Book book) {
        table.add(book);
        events.publishEvent(new BookChanged(book.isbn()));
    }
}
