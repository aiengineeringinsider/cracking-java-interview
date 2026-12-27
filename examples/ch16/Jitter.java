// java @target/lab-16 examples/ch16/Jitter.java
import org.springframework.core.retry.RetryPolicy;

/** 1,000 clients fail together. How many come back in the same 10 milliseconds? */
long busiest(Duration jitter) {
    var policy = RetryPolicy.builder().delay(Duration.ofMillis(100)).jitter(jitter).build();
    return IntStream.range(0, 1_000)
        .mapToObj(client -> policy.getBackOff().start().nextBackOff())
        .collect(Collectors.groupingBy(pause -> pause / 10, Collectors.counting()))
        .values().stream().max(Long::compare).orElseThrow();
}

void main() {
    IO.println(busiest(Duration.ZERO));                            // => 1000
    IO.println(busiest(Duration.ofMillis(200)) < 100);             // => true
}
