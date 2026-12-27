package lab16;

import java.time.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.retry.*;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication
@EnableResilientMethods                  // Without this line, @ConcurrencyLimit does nothing
class OrdersApp {
    void main(String[] args) { SpringApplication.run(OrdersApp.class, args); }

    @Bean Clock clock() { return Clock.systemUTC(); }

    /** Two more tries, after about 50 and 100 ms, and only if a new try can help. */
    @Bean RetryTemplate retry() {
        return new RetryTemplate(RetryPolicy.builder()
            .maxRetries(2)
            .delay(Duration.ofMillis(50)).multiplier(2).jitter(Duration.ofMillis(50))
            .timeout(Duration.ofMillis(800))
            .predicate(SafeCatalog::isFailure)
            .build());
    }
}
