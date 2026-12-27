package lab13;

import org.springframework.data.jpa.repository.*;

public interface Customers extends JpaRepository<Customer, String> {
    @Modifying
    @Query("""
        update Customer c set c.cents = c.cents - :cents
        where c.name = :name and c.cents >= :cents""")
    int charge(String name, long cents);
}
