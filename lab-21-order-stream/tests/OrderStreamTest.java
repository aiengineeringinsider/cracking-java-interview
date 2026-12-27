package lab21;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
@Import({Containers.class, OrderStreamTest.Support.class})
class OrderStreamTest {
    /** The person who looks at the failed events. */
    static class Support {
        final Map<String, ConsumerRecord<String, String>> failed = new ConcurrentHashMap<>();

        @KafkaListener(topics = "orders-dlt", groupId = "support")
        void on(ConsumerRecord<String, String> event) { failed.put(event.key(), event); }
    }

    @Autowired Publisher publisher;
    @Autowired Sales sales;
    @Autowired Lag lag;
    @Autowired Support support;
    @Autowired JdbcClient db;
    @Autowired KafkaTemplate<String, String> kafka;
    @Autowired KafkaListenerEndpointRegistry listeners;

    final String isbn = "isbn-" + UUID.randomUUID();
    final String order = "order-" + UUID.randomUUID();

    @BeforeEach void theReaderWorks() {
        listeners.getListenerContainer("sales").start();
    }

    void untilAllIsRead() {
        await().atMost(Duration.ofSeconds(30)).until(() -> lag.of("sales", "orders") == 0);
    }

    List<String> steps(String orderId) {
        return db.sql("select step from order_steps where order_id = ? order by nr").param(orderId)
            .query(String.class).list();
    }

    @Test void theEventsOfOneOrderStayInTheirOrder() {
        var orders = IntStream.range(0, 50).mapToObj(i -> order + i).toList();
        for (var type : List.of("placed", "paid", "sent"))
            for (var o : orders) publisher.send(OrderEvent.of(o, type, isbn, 1));
        kafka.flush();
        untilAllIsRead();
        assertThat(orders).allSatisfy(o -> assertThat(steps(o)).containsExactly("placed", "paid", "sent"));
        assertThat(sales.sold(isbn)).isEqualTo(50);
    }

    @Test void theSameEventCountsOnlyOnce() throws Exception {
        var event = OrderEvent.of(order, "placed", isbn, 2);
        for (int i = 0; i < 5; i++) publisher.send(event).get();
        untilAllIsRead();
        assertThat(sales.sold(isbn)).isEqualTo(2);
    }

    @Test void aBrokenEventDoesNotStopThePartition() throws Exception {
        kafka.send("orders", order, "this is not JSON").get();
        publisher.send(OrderEvent.of(order, "placed", isbn, 1)).get();       // The same key: right behind it
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertThat(sales.sold(isbn)).isEqualTo(1));
        await().atMost(Duration.ofSeconds(20)).until(() -> support.failed.containsKey(order));
        var failed = support.failed.get(order);
        assertThat(failed.value()).isEqualTo("this is not JSON");
        assertThat(failed.headers().lastHeader("kafka_dlt-exception-message")).isNotNull();
    }

    @Test void aShortProblemOfTheDatabaseLosesNothing() throws Exception {
        db.sql("alter table sales rename to sales_away").update();
        try {
            publisher.send(OrderEvent.of(order, "placed", isbn, 3)).get();
            Thread.sleep(300);                                               // The first try fails
        } finally {
            db.sql("alter table sales_away rename to sales").update();
        }
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertThat(sales.sold(isbn)).isEqualTo(3));
        assertThat(support.failed).doesNotContainKey(order);
    }

    @Test void theLagGrowsWhileTheReaderIsOff() throws Exception {
        untilAllIsRead();
        listeners.getListenerContainer("sales").stop();
        for (int i = 0; i < 40; i++) publisher.send(OrderEvent.of(order + i, "placed", isbn, 1)).get();
        assertThat(lag.of("sales", "orders")).isEqualTo(40);
        assertThat(lag.of("a-new-group", "orders")).isGreaterThanOrEqualTo(40);
        listeners.getListenerContainer("sales").start();
        untilAllIsRead();
        assertThat(sales.sold(isbn)).isEqualTo(40);
    }

    @Test void theLogBuildsTheTablesAgain() throws Exception {
        for (int i = 0; i < 20; i++) publisher.send(OrderEvent.of(order + i, "placed", isbn, 2)).get();
        untilAllIsRead();
        db.sql("update sales set sold = sold * 10").update();                // The bug of last week
        sales.rebuild();
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> assertThat(sales.sold(isbn)).isEqualTo(40));
    }
}
