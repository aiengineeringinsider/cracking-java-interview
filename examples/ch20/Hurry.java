// java @target/lab-17 examples/ch20/Hurry.java
import com.rabbitmq.client.*;
import org.testcontainers.rabbitmq.RabbitMQContainer;

/** 100 of 2,000 newsletters are sent, and a login code comes. How many go out before it? */
void compare(Connection broker) throws Exception {
    IO.println("one queue: " + before(broker, "mail", Map.of()));         // => one queue: 1900
    Map<String, Object> priority = Map.of("x-max-priority", 10);
    IO.println("priority: " + before(broker, "mail", priority));          // => priority: 250
    IO.println("two queues: " + before(broker, "code", Map.of()));        // => two queues: 0
}

int before(Connection broker, String urgent, Map<String, Object> settings) throws Exception {
    var channel = broker.createChannel();
    var queues = new HashSet<>(List.of("mail", urgent));
    for (var queue : queues) channel.queueDeclare(queue, true, false, false, settings);
    for (int i = 0; i < 2_000; i++) channel.basicPublish("", "mail", null, "news".getBytes());

    var sent = new AtomicInteger();
    var hundred = new CountDownLatch(1);
    var goOn = new CountDownLatch(1);
    var result = new CompletableFuture<Integer>();
    for (var queue : queues) {                                   // One worker for each queue
        var worker = broker.createChannel();
        worker.basicQos(250);                                    // In reserve, as in Spring
        worker.basicConsume(queue, false, (_, mail) -> {
            worker.basicAck(mail.getEnvelope().getDeliveryTag(), false);
            if (new String(mail.getBody()).equals("code")) result.complete(sent.get() - 100);
            else if (sent.incrementAndGet() == 100) {
                hundred.countDown();
                try { goOn.await(); } catch (InterruptedException e) { return; }
            }
        }, _ -> {});
    }
    hundred.await();
    Thread.sleep(300);                                           // The broker fills the reserve again
    var first = new AMQP.BasicProperties.Builder().priority(9).build();
    channel.basicPublish("", urgent, first, "code".getBytes());
    Thread.sleep(300);
    goOn.countDown();
    int newsletters = result.get();
    for (var queue : queues) channel.queueDelete(queue);
    return newsletters;
}

void main() throws Exception {
    try (var container = new RabbitMQContainer("rabbitmq:4-alpine")) {
        container.start();
        var factory = new ConnectionFactory();
        factory.setUri(container.getAmqpUrl());
        try (var broker = factory.newConnection()) {
            compare(broker);
        }
    }
}
