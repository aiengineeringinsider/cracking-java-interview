// java @target/lab-18 examples/ch18/Partition.java
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.*;

/** Sends a command from inside the container, also without a network. Returns the first word. */
String redis(GenericContainer<?> node, String... command) throws Exception {
    var line = new ArrayList<>(List.of("redis-cli"));
    line.addAll(List.of(command));
    return node.execInContainer(line.toArray(String[]::new)).getStdout().strip().split(" ")[0];
}

void main() throws Exception {
    try (var network = Network.newNetwork();
         var main = new GenericContainer<>("redis:8-alpine")
             .withNetwork(network).withNetworkAliases("main");
         var copy = new GenericContainer<>("redis:8-alpine").withNetwork(network)
             .withCommand("redis-server --replicaof main 6379 --repl-timeout 3")) {
        main.start();
        copy.start();
        redis(main, "config", "set", "repl-ping-replica-period", "1");
        redis(main, "set", "stock", "1");
        while (!redis(copy, "get", "stock").equals("1")) Thread.sleep(100);      // The copy has it
        DockerClientFactory.lazyClient().disconnectFromNetworkCmd()
            .withNetworkId(network.getId()).withContainerId(copy.getContainerId()).exec();

        // Answer always, and accept that the two copies disagree
        IO.println(redis(main, "set", "stock", "0"));   // => OK
        IO.println(redis(main, "get", "stock"));        // => 0
        IO.println(redis(copy, "get", "stock"));        // => 1

        // Agree always, and accept that somebody gets no answer
        redis(main, "config", "set", "min-replicas-to-write", "1");
        redis(main, "config", "set", "min-replicas-max-lag", "1");
        redis(copy, "config", "set", "replica-serve-stale-data", "no");
        Thread.sleep(5_000);                            // Both notice the lost connection
        IO.println(redis(main, "set", "stock", "5"));   // => NOREPLICAS
        IO.println(redis(copy, "get", "stock"));        // => MASTERDOWN
    }
}
