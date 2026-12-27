package lab17;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Counts the sold copies of each book. */
@Component
class Sales {
    private final JdbcClient db;

    Sales(JdbcClient db) { this.db = db; }

    @RabbitListener(queues = Broker.SALES)
    public void on(OrderPlaced event) {
        db.sql("""
            insert into sales (isbn, copies) values (?, 1)
            on conflict (isbn) do update set copies = sales.copies + 1
            """).param(event.isbn()).update();
    }
}
