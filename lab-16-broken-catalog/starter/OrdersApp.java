package lab16;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
class OrdersApp {
    void main(String[] args) { SpringApplication.run(OrdersApp.class, args); }

    @Bean Clock clock() { return Clock.systemUTC(); }
}
