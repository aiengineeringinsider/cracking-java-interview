package lab15.orders;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class OrdersApp {
    public static void main(String[] args) {
        new SpringApplicationBuilder(OrdersApp.class).properties("spring.config.name=orders").run(args);
    }
}
