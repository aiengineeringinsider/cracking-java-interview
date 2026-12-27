package lab24;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The orders of the shop. Each statement names the customer. */
@Repository
public class Orders {
    public record Order(String number, String book, String status) {}

    private final JdbcClient db;

    Orders(JdbcClient db) { this.db = db; }

    public List<Order> of(String customer) {
        return db.sql("select number, book, status from orders where customer = ? order by 1")
            .param(customer).query(Order.class).list();
    }

    /** True if this call cancelled the order. A second call changes nothing. */
    public boolean cancel(String number, String customer) {
        return db.sql("""
            update orders set status = 'CANCELLED'
            where number = ? and customer = ? and status = 'NEW'""")
            .params(number, customer).update() == 1;
    }
}
