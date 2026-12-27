package lab17;

import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class Shop {
    private final JdbcClient db;
    private final RabbitTemplate rabbit;

    Shop(JdbcClient db, RabbitTemplate rabbit) {
        this.db = db;
        this.rabbit = rabbit;
    }

    @Transactional
    public UUID place(String isbn) {
        var order = UUID.randomUUID();
        db.sql("insert into orders (id, isbn) values (?, ?)").params(order, isbn).update();
        var event = new OrderPlaced(UUID.randomUUID(), order, isbn);
        rabbit.convertAndSend(Broker.ORDERS, "order.placed", event);
        return order;
    }
}
