package lab21;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.AbstractConsumerSeekAware;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.json.JsonMapper;

/** Counts the sold copies. The tables are only a copy of the log, and the log can build them again. */
@Component
public class Sales extends AbstractConsumerSeekAware {
    private final JdbcClient db;
    private final JsonMapper json;
    private final TransactionTemplate transaction;

    public Sales(JdbcClient db, JsonMapper json, TransactionTemplate transaction) {
        this.db = db;
        this.json = json;
        this.transaction = transaction;
    }

    @KafkaListener(id = "sales", topics = "orders")
    public void on(String text) {
        var event = json.readValue(text, OrderEvent.class);
        transaction.executeWithoutResult(status -> {
            int isNew = db.sql("insert into processed values (?) on conflict do nothing").param(event.id()).update();
            if (isNew == 0) return;
            db.sql("insert into order_steps (order_id, step) values (?, ?)")
                .params(event.orderId(), event.type()).update();
            if (event.type().equals("placed"))
                db.sql("""
                    insert into sales values (?, ?)
                    on conflict (isbn) do update set sold = sales.sold + excluded.sold""")
                    .params(event.isbn(), event.quantity()).update();
        });
    }

    /** Empties the tables, and reads the log again from its first event. */
    public void rebuild() {
        db.sql("truncate processed, sales, order_steps").update();
        seekToBeginning();
    }

    public int sold(String isbn) {
        return db.sql("select sold from sales where isbn = ?").param(isbn).query(Integer.class).optional().orElse(0);
    }
}
