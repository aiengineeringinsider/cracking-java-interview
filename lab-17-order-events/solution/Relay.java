package lab17;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.SECONDS;

import java.util.concurrent.CompletableFuture;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Brings the events from the table to the broker. */
@Component
class Relay {
    record Row(long id, String type, String body) {}

    private final JdbcClient db;
    private final RabbitTemplate rabbit;

    Relay(JdbcClient db, RabbitTemplate rabbit) {
        this.db = db;
        this.rabbit = rabbit;
    }

    /** Sends up to 100 events. The rows go away only after the broker confirmed all of them. */
    @Scheduled(fixedDelayString = "${relay.delay}")
    @Transactional
    public int send() {
        var rows = db.sql("select * from outbox order by id limit 100 for update skip locked")
            .query(Row.class).list();
        if (rows.isEmpty()) return 0;
        var receipts = rows.stream().map(this::publish).toList();
        for (var receipt : receipts)
            if (!receipt.orTimeout(5, SECONDS).join().ack())
                throw new IllegalStateException("The broker did not take an event");
        db.sql("delete from outbox where id in (:ids)")
            .param("ids", rows.stream().map(Row::id).toList()).update();
        return rows.size();
    }

    /** The answer of the broker comes later, one for each message. */
    private CompletableFuture<CorrelationData.Confirm> publish(Row row) {
        var message = MessageBuilder.withBody(row.body().getBytes(UTF_8))
            .setContentType("application/json").build();
        var receipt = new CorrelationData();
        rabbit.send(Broker.ORDERS, row.type(), message, receipt);
        return receipt.getFuture();
    }
}
