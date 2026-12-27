package lab13;

import jakarta.persistence.*;

@Entity
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String isbn;
    private String title;
    private long cents;
    private int stock;

    @ManyToOne(fetch = FetchType.LAZY)             // The default is EAGER
    private Author author;

    protected Book() {}                            // For JPA

    public Book(String isbn, String title, long cents, int stock, Author author) {
        this.isbn = isbn;
        this.title = title;
        this.cents = cents;
        this.stock = stock;
        this.author = author;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public long getCents() { return cents; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public Author getAuthor() { return author; }
}
