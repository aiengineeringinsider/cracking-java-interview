package lab21;

import java.util.concurrent.ExecutionException;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;

/** How many events wait for a group? This number needs an alert, not the processor. */
@Component
public class Lag {
    private final KafkaAdmin settings;

    public Lag(KafkaAdmin settings) { this.settings = settings; }

    public long of(String group, String topic) throws ExecutionException, InterruptedException {
        // TODO: for each partition, the last offset minus the position of the group
        throw new UnsupportedOperationException("TODO: of");
    }
}
