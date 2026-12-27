// java @target/lab-17 examples/ch17/IdleReader.java
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.testcontainers.kafka.KafkaContainer;

/** One group has five readers, and the topic has three partitions. */
void main() throws Exception {
    try (var broker = new KafkaContainer("apache/kafka-native:4.3.0")) {
        broker.start();
        Map<String, Object> settings = Map.of(
            "bootstrap.servers", broker.getBootstrapServers(), "group.id", "mail");
        try (var admin = Admin.create(settings)) {
            admin.createTopics(List.of(new NewTopic("orders", 3, (short) 1))).all().get();
        }
        var text = new StringDeserializer();
        var readers = Stream.generate(() -> new KafkaConsumer<>(settings, text, text)).limit(5).toList();
        readers.forEach(reader -> reader.subscribe(List.of("orders")));
        for (int round = 0; round < 60; round++)                    // They agree who reads what
            readers.forEach(reader -> reader.poll(Duration.ofMillis(100)));
        IO.println(readers.stream().map(reader -> reader.assignment().size()).sorted().toList());
        readers.forEach(KafkaConsumer::close);
    }
}
// => [0, 0, 1, 1, 1]
