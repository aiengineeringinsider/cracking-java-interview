package lab13;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** This class is correct for one user. It has three defects for many users. */
@Service
public class Shop {
    private final Books books;
    private final Customers customers;
    private final Purchases purchases;

    public Shop(Books books, Customers customers, Purchases purchases) {
        this.books = books;
        this.customers = customers;
        this.purchases = purchases;
    }

    /** All books with their authors, sorted by title. TODO: one SQL statement, and not 51. */
    @Transactional(readOnly = true)
    public List<BookLine> catalog() {
        return books.findAll(Sort.by("title")).stream()
            .map(book -> new BookLine(book.getTitle(), book.getAuthor().getName())).toList();
    }

    /** TODO: never sell a copy two times, and change nothing if the credit is not sufficient. */
    @Transactional
    public Long buy(String isbn, int quantity, String customer) throws NoCreditException {
        var book = books.findByIsbn(isbn).orElseThrow();
        if (book.getStock() < quantity) throw new SoldOutException(isbn);
        book.setStock(book.getStock() - quantity);
        var account = customers.findById(customer).orElseThrow();
        long cents = book.getCents() * quantity;
        if (account.getCents() < cents) throw new NoCreditException(customer);
        account.setCents(account.getCents() - cents);
        return purchases.save(new Purchase(isbn, customer, quantity)).getId();
    }
}
