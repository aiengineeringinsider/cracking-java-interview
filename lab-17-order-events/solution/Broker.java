package lab17;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;
import tools.jackson.databind.json.JsonMapper;

/** One exchange for the events of the shop, and one queue for each reader. */
@Configuration
class Broker {
    static final String ORDERS = "orders", SALES = "sales", DEAD = "sales.dead";

    @Bean TopicExchange orderEvents() { return new TopicExchange(ORDERS); }

    /** A message that fails goes to the second queue, and this one continues. */
    @Bean Queue salesQueue() {
        return QueueBuilder.durable(SALES).quorum()
            .deadLetterExchange("").deadLetterRoutingKey(DEAD).build();
    }

    @Bean Queue deadLetters() { return QueueBuilder.durable(DEAD).quorum().build(); }

    @Bean Binding salesReadsOrders() {
        return BindingBuilder.bind(salesQueue()).to(orderEvents()).with("order.*");
    }

    @Bean MessageConverter json(JsonMapper mapper) { return new JacksonJsonMessageConverter(mapper); }
}
