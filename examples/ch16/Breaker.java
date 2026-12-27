// java @target/lab-16 examples/ch16/Breaker.java
import io.github.resilience4j.circuitbreaker.*;

void main() throws Exception {
    var settings = CircuitBreakerConfig.custom()
        .slidingWindowSize(10).minimumNumberOfCalls(5).failureRateThreshold(50)
        .slowCallDurationThreshold(Duration.ofMillis(300)).slowCallRateThreshold(50)
        .waitDurationInOpenState(Duration.ofMillis(200)).permittedNumberOfCallsInHalfOpenState(1)
        .build();
    var breaker = CircuitBreaker.of("catalog", settings);
    breaker.getEventPublisher().onStateTransition(e -> IO.println(e.getStateTransition()));

    Runnable broken = () -> { throw new IllegalStateException("503"); };
    var tried = new AtomicInteger();
    for (int i = 0; i < 20; i++)
        try {
            breaker.executeRunnable(() -> { tried.incrementAndGet(); broken.run(); });
        } catch (CallNotPermittedException refused) {                  // The breaker is open
        } catch (IllegalStateException failed) {}
    IO.println("20 orders, " + tried + " calls");
    Thread.sleep(250);
    IO.println(breaker.executeSupplier(() -> "999 cents"));
}
// => State transition from CLOSED to OPEN
// => 20 orders, 5 calls
// => State transition from OPEN to HALF_OPEN
// => State transition from HALF_OPEN to CLOSED
// => 999 cents
