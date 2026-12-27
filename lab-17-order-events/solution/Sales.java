package lab17;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Counts the sold copies of each book. */
@Component
class Sales {
    private final JdbcClient db;

    Sales(JdbcClient db) { this.db = db; }

    /** Each event counts one time, also if it arrives again. */
    @RabbitListener(queues = Broker.SALES)
    @Transactional
    public void on(OrderPlaced event) {
        int isNew = db.sql("insert into processed (event) values (?) on conflict do nothing")
            .param(event.id()).update();
        if (isNew == 0) return;
        db.sql("""
            insert into sales (isbn, copies) values (?, 1)
            on conflict (isbn) do update set copies = sales.copies + 1
            """).param(event.isbn()).update();
    }
}
