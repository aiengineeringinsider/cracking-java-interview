// java @target/lab-11 examples/ch11/YourBeanWins.java
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.*;

interface Mailer { void send(String customer); }

@AutoConfiguration static class MailerAutoConfiguration {              // From the library
    @Bean @ConditionalOnMissingBean
    Mailer mailer() { return customer -> IO.println("library: " + customer); }
}

@Configuration static class YourApplication {
    @Bean Mailer mailer() { return customer -> IO.println("yours: " + customer); }
}

void main() {
    var library = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(MailerAutoConfiguration.class));
    library.run(spring -> spring.getBean(Mailer.class).send("Ana"));       // => library: Ana
    library.withUserConfiguration(YourApplication.class)
        .run(spring -> spring.getBean(Mailer.class).send("Ana"));          // => yours: Ana
}
