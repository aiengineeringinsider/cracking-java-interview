package lab13;

import static org.assertj.core.api.Assertions.*;

import jakarta.persistence.EntityManagerFactory;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
@Import(TestDatabase.class)
class ShopTest {
    @Autowired private Shop shop;
    @Autowired private JdbcClient db;
    @Autowired private EntityManagerFactory jpa;

    @BeforeEach void aNewShop() {
        db.sql("truncate purchase, book, author, customer").update();
        db.sql("insert into author (name) select 'Author ' || n from generate_series(100, 149) n").update();
        db.sql("""
            insert into book (isbn, title, cents, stock, author_id)
            select '978' || a.name, 'Title of ' || a.name, 1000, 10, a.id from author a""").update();
        db.sql("insert into customer values ('Ana', 1000000), ('Ben', 1500)").update();
    }

    private static final String ISBN = "978Author 100";

    private int number(String query) { return db.sql(query).query(Integer.class).single(); }
    private int stock() { return number("select stock from book where isbn = '" + ISBN + "'"); }

    @Test void theCatalogHasAllBooksInOrder() {
        assertThat(shop.catalog()).hasSize(50).startsWith(new BookLine("Title of Author 100", "Author 100"))
            .endsWith(new BookLine("Title of Author 149", "Author 149"));
    }

    @Test void theCatalogNeedsOneStatement() {
        var statistics = jpa.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        shop.catalog();
        assertThat(statistics.getPrepareStatementCount()).as("SQL statements for 50 books").isEqualTo(1);
    }

    @Test void aPurchaseChangesTheStockAndTheCredit() throws Exception {
        assertThat(shop.buy(ISBN, 2, "Ana")).isNotNull();
        assertThat(stock()).isEqualTo(8);
        assertThat(number("select cents from customer where name = 'Ana'")).isEqualTo(998_000);
        assertThat(number("select sum(quantity) from purchase")).isEqualTo(2);
    }

    @Test void refusesMoreThanTheStock() {
        assertThatThrownBy(() -> shop.buy(ISBN, 11, "Ana")).isInstanceOf(SoldOutException.class);
        assertThat(stock()).isEqualTo(10);
    }

    /** Starts all calls at the same moment, and returns how many had success. */
    private int together(int calls, Callable<?> work) throws InterruptedException {
        var start = new CountDownLatch(1);
        var good = new AtomicInteger();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < calls; i++)
                pool.submit(() -> { start.await(); work.call(); return good.incrementAndGet(); });
            start.countDown();
        }
        return good.get();
    }

    @Test void neverSellsTheSameCopyTwoTimes() throws Exception {
        int sold = together(40, () -> shop.buy(ISBN, 1, "Ana"));
        assertThat(sold).as("sold copies of 10").isEqualTo(10);
        assertThat(stock()).isZero();
        assertThat(number("select count(*) from purchase")).isEqualTo(10);
    }

    @Test void aCustomerCannotSpendTheSameMoneyTwoTimes() throws Exception {
        assertThat(together(8, () -> shop.buy(ISBN, 1, "Ben"))).as("orders of 10 euros with 15 euros").isEqualTo(1);
        assertThat(stock()).isEqualTo(9);
        assertThat(number("select cents from customer where name = 'Ben'")).isEqualTo(500);
    }

    @Test void withoutCreditNothingChanges() {
        assertThatThrownBy(() -> shop.buy(ISBN, 2, "Ben")).isInstanceOf(NoCreditException.class);
        assertThat(stock()).as("the book goes back").isEqualTo(10);
        assertThat(number("select count(*) from purchase")).isZero();
    }
}
