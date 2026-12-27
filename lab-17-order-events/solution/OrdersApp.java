package lab17;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
class OrdersApp {
    void main(String[] args) { SpringApplication.run(OrdersApp.class, args); }
}
