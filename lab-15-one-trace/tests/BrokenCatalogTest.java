package lab15;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import java.io.IOException;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.List;
import lab15.orders.OrdersApp;
import org.junit.jupiter.api.*;
import org.springframework.context.ConfigurableApplicationContext;

/** The catalog accepts connections, but it never answers. This is worse than no catalog. */
class BrokenCatalogTest {
    private static ServerSocket silent;
    private static ConfigurableApplicationContext orders;

    @BeforeAll static void start() throws IOException {
        silent = new ServerSocket(0);
        orders = TwoServicesTest.run(OrdersApp.class, "orders", InMemorySpanExporter.create(),
            "--catalog.url=http://localhost:" + silent.getLocalPort());
    }

    @AfterAll static void stop() throws IOException {
        silent.close();
        orders.close();
    }

    private static int status(String method, String path) throws Exception {
        var url = URI.create("http://localhost:" + TwoServicesTest.port(orders) + path);
        var request = HttpRequest.newBuilder(url)
            .method(method, HttpRequest.BodyPublishers.noBody()).build();
        return HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test void anOrderFailsFast() {
        assertTimeoutPreemptively(Duration.ofSeconds(4), () ->
            assertThat(status("POST", "/orders/9780441172719")).isEqualTo(503));
    }

    @Test void theOrdersStayAlive() {
        assertTimeoutPreemptively(Duration.ofSeconds(4), () -> {
            assertThat(status("GET", "/actuator/health")).as("health").isEqualTo(503);
            for (var probe : List.of("liveness", "readiness"))
                assertThat(status("GET", "/actuator/health/" + probe)).as(probe).isEqualTo(200);
        });
    }
}
