// java @target/lab-11 examples/ch11/Scopes.java
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.*;

@Scope("prototype") static class Basket {              // A new object for each request to Spring
    private final List<String> items = new ArrayList<>();
    List<String> add(String item) { items.add(item); return items; }
}

record Wrong(Basket basket) {                          // One basket, for ever
    List<String> buy(String item) { return basket.add(item); }
}

record Right(ObjectProvider<Basket> baskets) {         // Asks for a new one each time
    List<String> buy(String item) { return baskets.getObject().add(item); }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(
            Basket.class, Wrong.class, Right.class)) {
        spring.getBean(Wrong.class).buy("Ana's book");
        IO.println(spring.getBean(Wrong.class).buy("Ben's pen"));   // => [Ana's book, Ben's pen]
        spring.getBean(Right.class).buy("Ana's book");
        IO.println(spring.getBean(Right.class).buy("Ben's pen"));   // => [Ben's pen]
    }
}
