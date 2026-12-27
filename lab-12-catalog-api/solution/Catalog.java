package lab12;

import java.util.concurrent.ConcurrentSkipListMap;
import org.springframework.stereotype.Repository;

/** The books in memory, sorted by ISBN. Lab 13 puts them into PostgreSQL. */
@Repository
public class Catalog {
    private final ConcurrentSkipListMap<String, Book> books = new ConcurrentSkipListMap<>();

    public Book add(Book book) {
        if (books.putIfAbsent(book.isbn(), book) != null)
            throw new Problems.Conflict("the book " + book.isbn() + " exists already");
        return book;
    }

    public Book get(String isbn) {
        var book = books.get(isbn);
        if (book == null) throw new Problems.NotFound("no book " + isbn);
        return book;
    }

    /** The books after this ISBN. One more than necessary shows if there is a next page. */
    public Page<Book> after(String isbn, int limit) {
        var found = books.tailMap(isbn, false).values().stream().limit(limit + 1L).toList();
        if (found.size() <= limit) return new Page<>(found, null);
        var items = found.subList(0, limit);
        return new Page<>(items, items.getLast().isbn());
    }
}
