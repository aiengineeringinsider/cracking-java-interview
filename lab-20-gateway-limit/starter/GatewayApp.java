package lab20;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.*;

@SpringBootApplication
class GatewayApp {
    void main(String[] args) { SpringApplication.run(GatewayApp.class, args); }

    /** One route for each service. The limit is a filter, and it runs before the call. */
    @Bean RouterFunction<ServerResponse> orders(RateLimit limit,
                                                @Value("${orders.url}") String url) {
        return route("orders").route(path("/orders/**"), http())
            .before(uri(url)).filter(limit).build();
    }
}
