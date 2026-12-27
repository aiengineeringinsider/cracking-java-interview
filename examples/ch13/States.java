// java @target/lab-13 examples/ch13/States.java
import jakarta.persistence.*;

@Entity static class Book {
    @Id @GeneratedValue Long id;
    String title;
    protected Book() {}                                // For JPA
    Book(String title) { this.title = title; }
}

void main() {
    var jpa = new PersistenceConfiguration("shop").managedClass(Book.class)
        .property("jakarta.persistence.jdbc.url", "jdbc:tc:postgresql:18-alpine:///shop")
        .property("jakarta.persistence.schema-generation.database.action", "create")
        .createEntityManagerFactory();
    Long id = jpa.callInTransaction(em -> {
        var book = new Book("Dun");                    // New: only an object
        em.persist(book);                              // Managed
        book.title = "Dune";                           // The commit writes this change
        return book.id;
    });
    var book = jpa.callInTransaction(em -> em.find(Book.class, id));
    IO.println(book.title);                            // => Dune
    book.title = "Dune Messiah";                       // Detached: nobody sees this change
    IO.println(jpa.callInTransaction(em -> em.find(Book.class, id).title));    // => Dune
    jpa.runInTransaction(em -> em.merge(book));        // Copies it into a managed object
    IO.println(jpa.callInTransaction(em -> em.find(Book.class, id).title));    // => Dune Messiah
    jpa.close();
}
