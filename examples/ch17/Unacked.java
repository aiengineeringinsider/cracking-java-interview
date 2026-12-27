// java @target/lab-17 examples/ch17/Unacked.java
import com.rabbitmq.client.*;
import org.testcontainers.rabbitmq.RabbitMQContainer;

void main() throws Exception {
    try (var broker = new RabbitMQContainer("rabbitmq:4-alpine")) {
        broker.start();
        var factory = new ConnectionFactory();
        factory.setUri(broker.getAmqpUrl());
        try (var connection = factory.newConnection()) {
            Channel one = connection.createChannel(), two = connection.createChannel();
            one.queueDeclare("mail", true, false, false, null);
            one.basicPublish("", "mail", null, "order 77".getBytes());
            Thread.sleep(200);

            var message = one.basicGet("mail", false);   // false: we confirm it later
            sendMail(message);                           // => mail for order 77, again: false
            one.abort();                                 // The program dies before it confirms

            message = two.basicGet("mail", false);
            sendMail(message);                           // => mail for order 77, again: true
            two.basicAck(message.getEnvelope().getDeliveryTag(), false);
        }
    }
}

void sendMail(GetResponse message) {
    IO.println("mail for " + new String(message.getBody())
        + ", again: " + message.getEnvelope().isRedeliver());
}
