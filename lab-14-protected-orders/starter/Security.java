package lab14;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class Security {
    @Bean SecurityFilterChain api(HttpSecurity http) {
        return http
            .authorizeHttpRequests(rules -> rules
                .anyRequest().permitAll())                     // TODO: one rule for each address
            .oauth2ResourceServer(server -> server.jwt(withDefaults()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())                      // No cookie, thus no CSRF attack
            .build();
    }
}
