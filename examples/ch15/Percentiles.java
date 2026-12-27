// java @target/lab-15 examples/ch15/Percentiles.java
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

void main() {
    var timer = Timer.builder("orders").publishPercentiles(0.5, 0.99)
        .register(new SimpleMeterRegistry());
    for (int i = 0; i < 1_000; i++)
        timer.record(Duration.ofMillis(i % 50 == 0 ? 3_000 : 20));     // 2 of 100 are slow
    var times = timer.takeSnapshot();
    IO.println("average " + seconds(times.mean(TimeUnit.SECONDS)));    // => average 0.08 s
    for (var p : times.percentileValues())
        IO.println("p" + Math.round(100 * p.percentile())
            + " " + seconds(p.value(TimeUnit.SECONDS)));
    // => p50 0.02 s
    // => p99 3.09 s

    // Two instances of one service. A load balancer sends most requests to the first
    double[] first = repeat(10_000, 0.02), second = repeat(50, 3.0);
    IO.println("average of the two p99 " + seconds((p99(first) + p99(second)) / 2));
    // => average of the two p99 1.51 s
    var all = DoubleStream.concat(Arrays.stream(first), Arrays.stream(second)).toArray();
    IO.println("p99 of all requests " + seconds(p99(all)));
    // => p99 of all requests 0.02 s
}

double[] repeat(int times, double seconds) {
    return DoubleStream.generate(() -> seconds).limit(times).toArray();
}

double p99(double[] values) {
    return Arrays.stream(values).sorted().toArray()[(int) (values.length * 0.99)];
}

String seconds(double value) { return "%.2f s".formatted(value); }
