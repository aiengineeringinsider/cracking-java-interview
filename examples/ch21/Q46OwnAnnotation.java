// java @target/lab-11 examples/ch21/Q46OwnAnnotation.java
import java.lang.annotation.*;
import org.aspectj.lang.annotation.*;
import org.springframework.context.annotation.*;

@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
@interface Audited { String value(); }

@Aspect
static class AuditLog {
    /** Runs after each method that has the annotation and did not fail. */
    @AfterReturning("@annotation(audited)")
    public void write(Audited audited) { IO.println("audit: " + audited.value()); }
}

static class Shop {
    @Audited("price changed")
    public void changePrice(String isbn, long cents) {
        if (cents <= 0) throw new IllegalArgumentException("cents");
    }
}

@Configuration @EnableAspectJAutoProxy
static class App {
    @Bean Shop shop() { return new Shop(); }
    @Bean AuditLog auditLog() { return new AuditLog(); }
}

void main() {
    try (var spring = new AnnotationConfigApplicationContext(App.class)) {
        var shop = spring.getBean(Shop.class);
        shop.changePrice("dune", 999);                       // => audit: price changed
        try { shop.changePrice("dune", 0); } catch (IllegalArgumentException e) { IO.println("no audit"); }
        // => no audit
    }
}
