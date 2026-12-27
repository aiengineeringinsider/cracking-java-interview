// java @target/lab-17 examples/ch17/Poison.java
import com.rabbitmq.client.*;
import org.testcontainers.rabbitmq.RabbitMQContainer;

interface Answer { void send(Channel channel, long tag) throws IOException; }

/** Gives the message back each time, and counts how often it comes again. */
int deliveries(Channel channel, String queue, Answer answer) throws IOException {
    channel.queueDeclare(queue, true, false, false, Map.of("x-queue-type", "quorum"));
    channel.basicPublish("", queue, null, "not JSON".getBytes());
    int count = 0;
    for (int empty = 0; count < 500 && empty < 1_000; ) {
        var message = channel.basicGet(queue, false);
        if (message == null) { empty++; continue; }
        count++;
        answer.send(channel, message.getEnvelope().getDeliveryTag());
    }
    return count;
}

void main() throws Exception {
    try (var broker = new RabbitMQContainer("rabbitmq:4-alpine")) {
        broker.start();
        var factory = new ConnectionFactory();
        factory.setUri(broker.getAmqpUrl());
        try (var connection = factory.newConnection(); var channel = connection.createChannel()) {
            Answer nack = (c, tag) -> c.basicNack(tag, false, true), reject = (c, tag) -> c.basicReject(tag, true);
            IO.println("nack, again and again: " + deliveries(channel, "a", nack));     // => nack, again and again: 500
            IO.println("reject: " + deliveries(channel, "b", reject));                  // => reject: 21
        }
    }
}
