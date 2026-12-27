package lab17;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
class Shop {
    private final JdbcClient db;
    private final JsonMapper json;

    Shop(JdbcClient db, JsonMapper json) {
        this.db = db;
        this.json = json;
    }

    /** The order and its event are in one transaction. Both exist, or none of them. */
    @Transactional
    public UUID place(String isbn) {
        var order = UUID.randomUUID();
        db.sql("insert into orders (id, isbn) values (?, ?)").params(order, isbn).update();
        var event = new OrderPlaced(UUID.randomUUID(), order, isbn);
        db.sql("insert into outbox (type, body) values (?, ?)")
            .params("order.placed", json.writeValueAsString(event)).update();
        return order;
    }
}
