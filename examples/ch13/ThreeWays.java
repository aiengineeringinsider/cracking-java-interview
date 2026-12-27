// java @target/lab-13 examples/ch13/ThreeWays.java
// Measures three ways to sell the last copy only one time. The numbers depend on your computer.
import com.zaxxer.hikari.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

JdbcClient db;
TransactionTemplate tx;
final AtomicInteger retries = new AtomicInteger();

/** 1. One statement checks and changes. */
boolean atomicUpdate(int id) {
    return db.sql("update book set stock = stock - 1 where id = ? and stock >= 1")
        .param(id).update() == 1;
}

/** 2. The first one locks the row, and all others wait. */
boolean selectForUpdate(int id) {
    return tx.execute(_ -> {
        int stock = db.sql("select stock from book where id = ? for update")
            .param(id).query(Integer.class).single();
        if (stock < 1) return false;
        db.sql("update book set stock = ? where id = ?").params(stock - 1, id).update();
        return true;
    });
}

/** 3. No lock. The update fails if the version is not the same, and then we try again. */
boolean version(int id) {
    record Row(int stock, int version) {}
    while (true) {
        var row = db.sql("select stock, version from book where id = ?")
            .param(id).query(Row.class).single();
        if (row.stock() < 1) return false;
        int changed = db.sql(
            "update book set stock = ?, version = version + 1 where id = ? and version = ?")
            .params(row.stock() - 1, id, row.version()).update();
        if (changed == 1) return true;
        retries.incrementAndGet();
    }
}

void main() throws Exception {
    var config = new HikariConfig();
    config.setJdbcUrl("jdbc:tc:postgresql:18-alpine:///shop");
    config.setConnectionTimeout(60_000);
    try (var pool = new HikariDataSource(config)) {                    // 10 connections
        db = JdbcClient.create(pool);
        tx = new TransactionTemplate(new JdbcTransactionManager(pool));
        db.sql("create table book (id int primary key, stock int, version int)").update();
        for (int round = 1; round <= 3; round++)                       // The first is a warm-up
            for (int books : List.of(1, 1_000)) {
                measure(round, books, "atomic update    ", this::atomicUpdate);
                measure(round, books, "select for update", this::selectForUpdate);
                measure(round, books, "version          ", this::version);
            }
    }
}

/** 4,000 buyers at the same time, for one book or for 1,000 books. */
void measure(int round, int books, String name, IntPredicate buy) {
    db.sql("truncate book").update();
    db.sql("insert into book select n, 4000 / ?, 0 from generate_series(0, ?) n")
        .params(books, books - 1).update();
    retries.set(0);
    var sold = new AtomicInteger();
    long start = System.nanoTime();
    try (var buyers = Executors.newVirtualThreadPerTaskExecutor()) {
        for (int i = 0; i < 4_000; i++) {
            int id = i % books;
            buyers.submit(() -> { if (buy.test(id)) sold.incrementAndGet(); });
        }
    }
    long millis = (System.nanoTime() - start) / 1_000_000;
    if (round > 1) IO.println("%5d books  %s  %5d ms  sold %d  retries %d"
        .formatted(books, name, millis, sold.get(), retries.get()));
}
