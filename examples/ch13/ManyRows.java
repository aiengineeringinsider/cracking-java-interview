// java @target/lab-13 examples/ch13/ManyRows.java
// Raises the price of 100,000 books in three ways. The numbers depend on your computer.
import jakarta.persistence.*;

@Entity(name = "Book") static class Book {
    @Id Long id;
    long cents;
}

EntityManagerFactory jpa(int batch) {
    return new PersistenceConfiguration("shop" + batch).managedClass(Book.class)
        .property("jakarta.persistence.jdbc.url",
            "jdbc:tc:postgresql:18-alpine:///shop?TC_DAEMON=true")
        .property("hibernate.jdbc.batch_size", "" + batch).createEntityManagerFactory();
}

void measure(String name, Runnable work) {
    long start = System.nanoTime();
    work.run();
    IO.println("%-26s %6d ms".formatted(name, (System.nanoTime() - start) / 1_000_000));
}

void raiseEach(EntityManager em) {
    em.createQuery("from Book", Book.class).getResultList().forEach(book -> book.cents += 100);
}

void main() {
    try (var batches = jpa(50); var single = jpa(0)) {
        batches.runInTransaction(em -> em.createNativeQuery("""
            create table book as
            select n::bigint as id, 1000::bigint as cents from generate_series(1, 100000) n;
            alter table book add primary key (id)""").executeUpdate());
        for (int round = 1; round <= 2; round++) {
            measure("one statement", () -> batches.runInTransaction(em ->
                em.createQuery("update Book b set b.cents = b.cents + 100").executeUpdate()));
            measure("entities, batches of 50", () -> batches.runInTransaction(this::raiseEach));
            measure("entities, one by one", () -> single.runInTransaction(this::raiseEach));
        }
    }
}
