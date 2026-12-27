// java @target/lab-16 examples/ch16/RetryStorm.java
import org.springframework.core.retry.*;

RetryTemplate threeTries = new RetryTemplate(
    RetryPolicy.builder().maxRetries(2).delay(Duration.ZERO).build());
int calls;

String database() {
    calls++;
    throw new IllegalStateException("too many connections");
}

String catalog() { return threeTries.invoke(this::database); }
String orders()  { return threeTries.invoke(this::catalog); }
String browser() { return threeTries.invoke(this::orders); }

void main() {
    try {
        browser();
    } catch (IllegalStateException e) {
        IO.println("One click, " + calls + " calls to the database");    // => One click, 27 calls to the database
    }
}
