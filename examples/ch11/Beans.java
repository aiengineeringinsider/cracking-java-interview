// java @target/lab-11 examples/ch11/Beans.java
import org.springframework.context.annotation.*;

interface Mailer { void send(String customer); }

static class Orders {
    private final Mailer mailer;
    Orders(Mailer mailer) { this.mailer = mailer; }    // It asks for what it needs
    void place(String customer) { mailer.send(customer); }
}

@Configuration static class Shop {                     // The plan: which objects exist
    @Bean Mailer mailer() { return customer -> IO.println("mail to " + customer); }
    @Bean Orders orders(Mailer mailer) { return new Orders(mailer); }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(Shop.class)) {
        spring.getBean(Orders.class).place("Ana");     // => mail to Ana
        IO.println(spring.getBean(Mailer.class) == spring.getBean(Mailer.class)); // => true
    }
    new Orders(customer -> IO.println("test: " + customer)).place("Ben");         // => test: Ben
}
