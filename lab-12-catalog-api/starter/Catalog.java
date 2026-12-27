package lab12;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

/** The books in memory, in the order of their arrival. */
@Repository
public class Catalog {
    private final List<Book> books = new CopyOnWriteArrayList<>();

    /** TODO: Problems.Conflict if the ISBN exists already. */
    public Book add(Book book) {
        books.addFirst(book);
        return book;
    }

    /** TODO: Problems.NotFound */
    public Book get(String isbn) {
        return books.stream().filter(book -> book.isbn().equals(isbn)).findFirst().orElse(null);
    }

    /** TODO: the books after this ISBN, sorted by ISBN, and the cursor for the next page. */
    public Page<Book> after(String isbn, int limit) {
        return new Page<>(books.stream().limit(limit).toList(), null);
    }
}
