package lab17;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Brings the events from the table to the broker. */
@Component
class Relay {
    private final JdbcClient db;
    private final RabbitTemplate rabbit;

    Relay(JdbcClient db, RabbitTemplate rabbit) {
        this.db = db;
        this.rabbit = rabbit;
    }

    /** Sends up to 100 events and returns the number of them. */
    public int send() {
        return 0;                    // TODO This method must also run by itself, each 200 milliseconds
    }
}
