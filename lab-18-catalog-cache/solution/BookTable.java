package lab18;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class BookTable {
    private final JdbcClient db;

    BookTable(JdbcClient db) { this.db = db; }

    Optional<Book> find(String isbn) {
        return db.sql("select isbn, title, cents from book where isbn = ?").param(isbn)
            .query(Book.class).optional();
    }

    void add(Book book) {
        db.sql("insert into book (isbn, title, cents) values (?, ?, ?)")
            .params(book.isbn(), book.title(), book.cents()).update();
    }

    void setPrice(String isbn, long cents) {
        db.sql("update book set cents = ? where isbn = ?").params(cents, isbn).update();
    }
}
