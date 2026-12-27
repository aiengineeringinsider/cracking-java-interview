package lab14;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class Security {
    @Bean SecurityFilterChain api(HttpSecurity http) {
        return http
            .authorizeHttpRequests(rules -> rules              // The first rule that fits wins
                .requestMatchers(HttpMethod.GET, "/books/**").permitAll()
                .requestMatchers("/orders/**").hasRole("CUSTOMER")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().denyAll())                       // A new address is closed
            .oauth2ResourceServer(server -> server.jwt(withDefaults()))
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())                      // No cookie, thus no CSRF attack
            .build();
    }
}
