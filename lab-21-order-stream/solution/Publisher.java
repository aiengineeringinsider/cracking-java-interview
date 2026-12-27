package lab21;

import java.util.concurrent.CompletableFuture;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class Publisher {
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public Publisher(KafkaTemplate<String, String> kafka, JsonMapper json) { this.kafka = kafka; this.json = json; }

    /** The order is the key, so all events of one order are in one partition, in their order. */
    public CompletableFuture<SendResult<String, String>> send(OrderEvent event) {
        return kafka.send("orders", event.orderId(), json.writeValueAsString(event));
    }
}
