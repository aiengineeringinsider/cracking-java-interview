package lab17;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.rabbitmq.RabbitMQContainer;

/** The relay does not run by itself here. Each test calls it. */
@SpringBootTest(classes = OrdersApp.class,
    properties = {"relay.delay=1h", "logging.level.org.springframework.amqp=off"})
@Import(Containers.class)
class OrderEventsTest {
    @Autowired Shop shop;
    @Autowired Relay relay;
    @Autowired JdbcClient db;
    @Autowired RabbitTemplate rabbit;
    @Autowired RabbitAdmin admin;
    @Autowired RabbitMQContainer broker;
    @Autowired TransactionTemplate transaction;

    private int copies(String isbn) {
        return db.sql("select coalesce(sum(copies), 0) from sales where isbn = ?").param(isbn)
            .query(Integer.class).single();
    }

    private int waiting() { return db.sql("select count(*) from outbox").query(Integer.class).single(); }

    private void await1(String isbn) {
        await().atMost(Duration.ofSeconds(10)).until(() -> copies(isbn) == 1);
    }

    private void event(UUID id, String isbn) {
        rabbit.convertAndSend(Broker.ORDERS, "order.placed", new OrderPlaced(id, UUID.randomUUID(), isbn));
    }

    @Test void anOrderIsCounted() {
        shop.place("dune");
        relay.send();
        await1("dune");
    }

    @Test void anOrderThatDoesNotExistHasNoEvent() {
        transaction.executeWithoutResult(status -> {
            shop.place("ghost");
            status.setRollbackOnly();                          // The payment failed
        });
        shop.place("real");
        relay.send();
        await1("real");                                        // This event is behind the other one
        assertThat(copies("ghost")).isZero();
    }

    @Test void theShopIsOpenWhileTheBrokerIsOff() throws Exception {
        broker.execInContainer("rabbitmqctl", "stop_app");
        try {
            shop.place("storm");
            try { relay.send(); } catch (RuntimeException expected) {}
        } finally {
            broker.execInContainer("rabbitmqctl", "start_app");
        }
        await().atMost(Duration.ofSeconds(40)).ignoreExceptions().until(() -> {
            relay.send();
            return copies("storm") == 1;
        });
    }

    @Test void anEventThatNobodyTookStaysInTheTable() {
        admin.deleteExchange(Broker.ORDERS);                   // A mistake of an administrator
        try {
            shop.place("lost");
            try { relay.send(); } catch (RuntimeException expected) {}
            assertThat(waiting()).as("events in the outbox").isEqualTo(1);
        } finally {
            admin.initialize();                                // Everything is there again
        }
        relay.send();
        await1("lost");
    }

    @Test void theSameEventCountsOneTime() {
        var id = UUID.randomUUID();
        event(id, "twice");
        event(id, "twice");
        event(UUID.randomUUID(), "after");
        await1("after");
        assertThat(copies("twice")).isEqualTo(1);
    }

    @Test void aBadMessageDoesNotStopTheOthers() {
        event(UUID.randomUUID(), null);                        // The database refuses it
        rabbit.send(Broker.ORDERS, "order.placed", MessageBuilder.withBody("{\"id\":".getBytes())
            .setContentType("application/json").build());      // This is not even JSON
        event(UUID.randomUUID(), "good");
        await1("good");
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
            assertThat(admin.getQueueInfo(Broker.DEAD).getMessageCount()).as("dead letters").isEqualTo(2));
    }

    @Test void twoRelaysSendEachEventOneTime() throws Exception {
        admin.declareQueue(new Queue("audit"));
        admin.declareBinding(new Binding("audit", Binding.DestinationType.QUEUE, Broker.ORDERS, "#", null));
        for (int i = 0; i < 500; i++) shop.place("many");
        Callable<Integer> all = () -> {
            int sum = 0;
            for (int sent; (sent = relay.send()) > 0; ) sum += sent;
            return sum;
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(all);
            var second = pool.submit(all);
            assertThat(first.get() + second.get()).as("events from the outbox").isEqualTo(500);
        }
        await().untilAsserted(() ->
            assertThat(admin.getQueueInfo("audit").getMessageCount()).as("messages").isEqualTo(500));
    }
}
