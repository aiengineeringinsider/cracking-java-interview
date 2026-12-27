package lab24;

import static org.springframework.security.config.Customizer.withDefaults;

import com.openai.errors.OpenAIException;
import java.security.Principal;
import java.util.NoSuchElementException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;

@RestController
class Web {
    record Question(String text) {}
    record Decision(boolean yes) {}

    private final Assistant assistant;

    Web(Assistant assistant) { this.assistant = assistant; }

    @PostMapping("/chats/{chat}")
    Assistant.Reply ask(@PathVariable String chat, @RequestBody Question question, Principal login) {
        return assistant.ask(login.getName(), chat, question.text());
    }

    @PostMapping("/chats/{chat}/decision")
    Assistant.Reply decide(@PathVariable String chat, @RequestBody Decision decision,
            Principal login) {
        return assistant.decide(login.getName(), chat, decision.yes());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.CONFLICT) void nothingWaits() {}

    @ExceptionHandler(Budget.Exceeded.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS) void tooMuch() {}

    @ExceptionHandler(OpenAIException.class)              // The model is slow, busy, or gone
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE) void noModel() {}

    /** Two customers for the lab. Chapter 14 shows a real login. */
    @Configuration
    static class Security {
        @Bean SecurityFilterChain all(HttpSecurity http) {
            return http.authorizeHttpRequests(rules -> rules.anyRequest().authenticated())
                .httpBasic(withDefaults()).csrf(csrf -> csrf.disable()).build();
        }

        @Bean InMemoryUserDetailsManager users() {
            return new InMemoryUserDetailsManager(
                User.withUsername("anna").password("{noop}anna").roles("CUSTOMER").build(),
                User.withUsername("ben").password("{noop}ben").roles("CUSTOMER").build());
        }
    }
}
