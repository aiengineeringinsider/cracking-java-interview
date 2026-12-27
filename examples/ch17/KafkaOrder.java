// java @target/lab-17 examples/ch17/KafkaOrder.java
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.*;
import org.testcontainers.kafka.KafkaContainer;

/** Reads six events as a member of this group, and collects them for each order. */
Map<String, List<String>> read(String kafka, String group) {
    var events = new TreeMap<String, List<String>>();
    Map<String, Object> settings = Map.of("bootstrap.servers", kafka, "group.id", group,
        "auto.offset.reset", "earliest");
    var text = new StringDeserializer();
    try (var consumer = new KafkaConsumer<>(settings, text, text)) {
        consumer.subscribe(List.of("orders"));
        for (int count = 0; count < 6; )
            for (var event : consumer.poll(Duration.ofSeconds(1))) {
                events.computeIfAbsent(event.key(), k -> new ArrayList<>()).add(event.value());
                count++;
            }
        consumer.commitSync();                               // "This group has read until here"
    }
    return events;
}

void main() throws Exception {
    try (var broker = new KafkaContainer("apache/kafka-native:4.3.0")) {
        broker.start();
        String kafka = broker.getBootstrapServers();
        Map<String, Object> settings = Map.of("bootstrap.servers", kafka);
        try (var admin = Admin.create(settings)) {
            admin.createTopics(List.of(new NewTopic("orders", 3, (short) 1))).all().get();
        }
        var text = new StringSerializer();
        try (var producer = new KafkaProducer<>(settings, text, text)) {
            for (var type : List.of("placed", "paid", "sent"))
                for (var order : List.of("A", "B"))          // The key selects the partition
                    producer.send(new ProducerRecord<>("orders", order, type));
        }
        IO.println(read(kafka, "mail"));   // => {A=[placed, paid, sent], B=[placed, paid, sent]}
        IO.println(read(kafka, "report")); // => {A=[placed, paid, sent], B=[placed, paid, sent]}
    }
}
