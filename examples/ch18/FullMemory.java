// java @target/lab-18 examples/ch18/FullMemory.java
import org.testcontainers.containers.GenericContainer;

/** Writes 1,000 values of 10 kB into a Redis with 5 MB. Returns the last answer. */
String fill(String policy) throws Exception {
    try (var redis = new GenericContainer<>("redis:8-alpine")
            .withCommand("redis-server --maxmemory 5mb" + policy)) {
        redis.start();
        String write = "echo set book:$i " + "x".repeat(10_000);
        return redis.execInContainer("sh", "-c",
            "for i in $(seq 1 1000); do " + write + "; done | redis-cli | grep . | tail -1").getStdout().strip();
    }
}

void main() throws Exception {
    IO.println(fill(""));
    IO.println(fill(" --maxmemory-policy allkeys-lru"));
}
// => OOM command not allowed when used memory > 'maxmemory'.
// => OK
