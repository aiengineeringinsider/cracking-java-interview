package lab13;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /** All books with their authors, sorted by title. One statement for 50 books or 5,000. */
    @Transactional(readOnly = true)
    public List<BookLine> catalog() { return books.lines(); }

    /** The book, the money, and the purchase change together, or nothing changes. */
    @Transactional(rollbackFor = NoCreditException.class)      // By default, it would commit
    public Long buy(String isbn, int quantity, String customer) throws NoCreditException {
        var book = books.findByIsbn(isbn).orElseThrow();
        if (books.take(isbn, quantity) == 0) throw new SoldOutException(isbn);
        if (customers.charge(customer, book.getCents() * quantity) == 0)
            throw new NoCreditException(customer);
        return purchases.save(new Purchase(isbn, customer, quantity)).getId();
    }
}
