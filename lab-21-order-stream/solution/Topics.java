package lab21;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class Topics {
    @Bean NewTopic orders() { return TopicBuilder.name("orders").partitions(3).build(); }

    @Bean NewTopic failedOrders() { return TopicBuilder.name("orders-dlt").partitions(3).build(); }

    /** Spring Boot gives this bean to each listener. */
    @Bean DefaultErrorHandler errors(KafkaOperations<String, String> kafka) {
        var toSide = new DeadLetterPublishingRecoverer(kafka);
        var handler = new DefaultErrorHandler(toSide, new FixedBackOff(200, 3));
        handler.addNotRetryableExceptions(JacksonException.class);   // Broken text stays broken
        return handler;
    }
}
