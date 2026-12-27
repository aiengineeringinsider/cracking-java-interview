package lab13;

import jakarta.persistence.*;

@Entity
public class Customer {
    @Id private String name;
    private long cents;

    protected Customer() {}                        // For JPA

    public Customer(String name, long cents) {
        this.name = name;
        this.cents = cents;
    }

    public long getCents() { return cents; }
    public void setCents(long cents) { this.cents = cents; }
}
