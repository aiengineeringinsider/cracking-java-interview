// java @target/lab-17 examples/ch21/Q70Listener.java
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.*;
import org.springframework.context.annotation.*;
import org.springframework.kafka.annotation.*;
import org.springframework.kafka.config.*;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.*;
import org.springframework.util.backoff.FixedBackOff;
import org.testcontainers.kafka.KafkaContainer;

static String kafka;
static final CountDownLatch done = new CountDownLatch(3);

static class Mails {
    @KafkaListener(topics = "orders", groupId = "mail", concurrency = "3")
    public void on(ConsumerRecord<String, String> event) {
        if (event.value().equals("bad")) throw new IllegalStateException("no address");
        IO.println("mail for " + event.key());
        done.countDown();
    }

    @KafkaListener(topics = "orders-dlt", groupId = "support")
    public void failed(ConsumerRecord<String, String> event) {
        IO.println("a person looks at " + event.key());
        done.countDown();
    }
}

@Configuration @EnableKafka
static class App {
    @Bean Mails mails() { return new Mails(); }
    @Bean KafkaAdmin admin() { return new KafkaAdmin(Map.of("bootstrap.servers", kafka)); }
    @Bean NewTopic orders() { return new NewTopic("orders", 3, (short) 1); }
    @Bean NewTopic failed() { return new NewTopic("orders-dlt", 3, (short) 1); }

    @Bean KafkaTemplate<String, String> template() {
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(
            Map.of("bootstrap.servers", kafka), new StringSerializer(), new StringSerializer()));
    }

    /** Two more tries, and then the event goes to the topic orders-dlt. */
    @Bean ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            KafkaTemplate<String, String> template) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
        factory.setConsumerFactory(new DefaultKafkaConsumerFactory<>(
            Map.of("bootstrap.servers", kafka, "auto.offset.reset", "earliest"),
            new StringDeserializer(), new StringDeserializer()));
        factory.setCommonErrorHandler(new DefaultErrorHandler(
            new DeadLetterPublishingRecoverer(template), new FixedBackOff(100, 2)));
        return factory;
    }
}

void main() throws Exception {
    try (var broker = new KafkaContainer("apache/kafka-native:4.3.0")) {
        broker.start();
        kafka = broker.getBootstrapServers();
        try (var spring = new AnnotationConfigApplicationContext(App.class)) {
            @SuppressWarnings("unchecked")
            KafkaTemplate<String, String> template = spring.getBean(KafkaTemplate.class);
            template.send("orders", "order-1", "good").get();
            template.send("orders", "order-2", "bad").get();
            template.send("orders", "order-3", "good").get();
            IO.println("in time: " + done.await(30, TimeUnit.SECONDS));
        }
    }
}
