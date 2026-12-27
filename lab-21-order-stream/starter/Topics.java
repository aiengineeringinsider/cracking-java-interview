package lab21;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class Topics {
    @Bean NewTopic orders() { return TopicBuilder.name("orders").partitions(3).build(); }

    @Bean NewTopic failedOrders() { return TopicBuilder.name("orders-dlt").partitions(3).build(); }

    // TODO: a DefaultErrorHandler. Three more tries, and then the event goes to orders-dlt
}
