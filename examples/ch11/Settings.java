// java @target/lab-11 examples/ch11/Settings.java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.properties.*;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("shop")
record Shop(Duration timeout, @DefaultValue("3") int retries, String currency) {}

@EnableConfigurationProperties(Shop.class) static class App {}

void main() {
    var app = new SpringApplication(App.class);
    app.setDefaultProperties(Map.of("shop.timeout", "30s", "shop.currency", "EUR"));   // Weak
    System.setProperty("shop.timeout", "2s");                      // Stronger
    try (var spring = app.run("--shop.timeout=500ms")) {           // The strongest one wins
        IO.println(spring.getBean(Shop.class));
        // => Shop[timeout=PT0.5S, retries=3, currency=EUR]
    }
}
