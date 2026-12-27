// java @target/lab-11 examples/ch11/Lifecycle.java
import jakarta.annotation.*;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.*;

static class Prices {
    Prices() { IO.println("1 the constructor"); }
    @PostConstruct void load() { IO.println("2 @PostConstruct"); }
    @PreDestroy void close() { IO.println("5 @PreDestroy"); }
}

static class Watcher implements BeanPostProcessor {    // Sees each bean before you get it
    @Override public Object postProcessAfterInitialization(Object bean, String name) {
        if (bean instanceof Prices) IO.println("3 here a proxy can take its place");
        return bean;
    }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(Watcher.class, Prices.class)) {
        IO.println("4 the application works");
    }
    // => 1 the constructor
    // => 2 @PostConstruct
    // => 3 here a proxy can take its place
    // => 4 the application works
    // => 5 @PreDestroy
}
