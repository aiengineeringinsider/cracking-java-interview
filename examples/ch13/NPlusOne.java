// java @target/lab-13 examples/ch13/NPlusOne.java
import jakarta.persistence.*;
import org.hibernate.SessionFactory;

@Entity(name = "Author") static class Author {
    @Id @GeneratedValue Long id; String name;
    protected Author() {}
    Author(String name) { this.name = name; }
    String name() { return name; }                 // A lazy proxy needs a method, not a field
}
@Entity(name = "Book") static class Book {
    @Id @GeneratedValue Long id; String title;
    @ManyToOne(fetch = FetchType.LAZY) Author author;
    protected Book() {}
    Book(String title, Author author) { this.title = title; this.author = author; }
}

void main() {
    var jpa = new PersistenceConfiguration("shop")
        .managedClass(Author.class).managedClass(Book.class)
        .property("jakarta.persistence.jdbc.url", "jdbc:tc:postgresql:18-alpine:///shop")
        .property("jakarta.persistence.schema-generation.database.action", "create")
        .property("hibernate.generate_statistics", "true").createEntityManagerFactory();
    jpa.runInTransaction(em -> {
        for (int i = 1; i <= 100; i++) {
            var author = new Author("Author " + i);
            em.persist(author);
            em.persist(new Book("Book " + i, author));
        }
    });
    for (var query : List.of("from Book", "from Book b join fetch b.author")) {
        var statistics = jpa.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        jpa.runInTransaction(em -> em.createQuery(query, Book.class).getResultList()
            .forEach(book -> book.author.name()));                        // Needs the author
        IO.println(query + " = " + statistics.getPrepareStatementCount() + " SQL");
    }
    // => from Book = 101 SQL
    // => from Book b join fetch b.author = 1 SQL
    jpa.close();
}
