// java @target/lab-16 examples/ch16/ByAnnotation.java
import org.springframework.context.annotation.*;
import org.springframework.resilience.annotation.*;

@Configuration @EnableResilientMethods
static class App {
    @Bean Catalog catalog() { return new Catalog(); }
}

static class Catalog {
    int calls;

    @Retryable(delay = 10, jitter = 5)
    public String price(String isbn) {
        calls++;
        throw new IllegalStateException("503");
    }

    public String page(String isbn) { return price(isbn); }          // A call inside the object
    public int calls() { int n = calls; calls = 0; return n; }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(App.class)) {
        var catalog = spring.getBean(Catalog.class);
        try { catalog.price("dune"); } catch (IllegalStateException e) {}
        IO.println("price: " + catalog.calls() + " calls");          // => price: 4 calls
        try { catalog.page("dune"); } catch (IllegalStateException e) {}
        IO.println("page: " + catalog.calls() + " call");            // => page: 1 call
    }
}
