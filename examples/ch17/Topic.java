// java @target/lab-17 examples/ch17/Topic.java
import com.rabbitmq.client.*;
import org.testcontainers.rabbitmq.RabbitMQContainer;

void queue(Channel channel, String name, String pattern) throws IOException {
    channel.queueDeclare(name, true, false, false, null);
    channel.queueBind(name, "events", pattern);
}

void main() throws Exception {
    try (var broker = new RabbitMQContainer("rabbitmq:4-alpine")) {
        broker.start();
        var factory = new ConnectionFactory();
        factory.setUri(broker.getAmqpUrl());
        try (var connection = factory.newConnection()) {
            var channel = connection.createChannel();
            channel.exchangeDeclare("events", "topic");
            queue(channel, "sales", "order.placed");
            queue(channel, "mail", "order.*");
            queue(channel, "audit", "#");
            channel.confirmSelect();
            for (var type : List.of("order.placed", "order.cancelled", "book.new"))
                channel.basicPublish("events", type, null, "{}".getBytes());
            channel.waitForConfirmsOrDie();
            for (var name : List.of("sales", "mail", "audit"))
                IO.println(name + ": " + channel.messageCount(name));
            // => sales: 1
            // => mail: 2
            // => audit: 3
        }
    }
}
