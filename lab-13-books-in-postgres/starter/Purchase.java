package lab13;

import jakarta.persistence.*;

@Entity
public class Purchase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String isbn;
    private String customer;
    private int quantity;

    protected Purchase() {}                        // For JPA

    public Purchase(String isbn, String customer, int quantity) {
        this.isbn = isbn;
        this.customer = customer;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
}
