package lab13;

import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface Books extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);

    @Query("""
        select new lab13.BookLine(b.title, a.name)
        from Book b join b.author a order by b.title""")
    List<BookLine> lines();

    /** Checks and changes in one statement. The number of changed rows is the answer: 1 or 0. */
    @Modifying
    @Query("""
        update Book b set b.stock = b.stock - :quantity
        where b.isbn = :isbn and b.stock >= :quantity""")
    int take(String isbn, int quantity);
}
