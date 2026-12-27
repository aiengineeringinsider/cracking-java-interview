package lab16;

import static java.net.http.HttpRequest.BodyPublishers.noBody;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.*;

/** The order service, with real HTTP, and a catalog that has problems. */
class BrokenCatalogTest {
    private final HttpClient http = HttpClient.newHttpClient();
    private StubCatalog catalog;
    private ConfigurableApplicationContext orders;

    @BeforeEach void start() throws Exception {
        catalog = new StubCatalog();
        run();
    }

    private void run(String... more) throws Exception {
        var settings = new ArrayList<>(List.of("--server.port=0", "--catalog.url=" + catalog.url()));
        settings.addAll(List.of(more));
        orders = new SpringApplicationBuilder(OrdersApp.class, TestClock.class)
            .run(settings.toArray(String[]::new));
        order("dune");                                       // Now the last known price is there
        catalog.calls.set(0);
    }

    @AfterEach void stop() {
        orders.close();
        catalog.close();
    }

    private HttpResponse<String> send(String method, String path) throws Exception {
        var url = URI.create("http://localhost:" + orders.getEnvironment().getProperty("local.server.port") + path);
        var request = HttpRequest.newBuilder(url).method(method, noBody()).timeout(Duration.ofSeconds(20)).build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String order(String isbn) throws Exception { return send("POST", "/orders/" + isbn).body(); }

    private void later(Duration time) { orders.getBean(MovingClock.class).now = Instant.now().plus(time); }

    @Test void theCatalogWorks() throws Exception {
        assertThat(order("dune")).contains("999", "\"catalog\"");
        assertThat(catalog.calls).hasValue(1);
    }

    @Test void nobodySeesOneError() throws Exception {
        catalog.failNext = 1;
        assertThat(order("dune")).contains("999", "\"catalog\"");
        assertThat(catalog.calls).hasValue(2);
    }

    @Test void anUnknownBookIsAnAnswer() throws Exception {
        assertThat(send("POST", "/orders/unknown").statusCode()).isEqualTo(404);
        assertThat(catalog.calls).as("A second try cannot help").hasValue(1);
    }

    @Test void aSlowCatalogDoesNotMakeSlowOrders() throws Exception {
        catalog.delay = Duration.ofSeconds(2);
        long start = System.nanoTime();
        assertThat(order("dune")).contains("999", "\"last known\"");
        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(1500));
    }

    @Test void noPriceIsInvented() throws Exception {
        catalog.broken = true;
        var answer = send("POST", "/orders/emma");
        assertThat(answer.statusCode()).isEqualTo(503);
        assertThat(answer.headers().firstValue("Retry-After")).isPresent();
    }

    @Test void aBrokenCatalogGetsAPause() throws Exception {
        catalog.broken = true;
        for (int i = 0; i < 20; i++) assertThat(order("dune")).contains("\"last known\"");
        assertThat(catalog.calls).as("20 orders").hasValue(5);
    }

    @Test void afterThePauseOneCallDecides() throws Exception {
        catalog.broken = true;
        for (int i = 0; i < 5; i++) order("dune");
        later(Duration.ofSeconds(11));
        for (int i = 0; i < 5; i++) order("dune");
        assertThat(catalog.calls).as("5, and one test").hasValue(6);
        catalog.broken = false;
        later(Duration.ofSeconds(30));
        assertThat(order("dune")).contains("\"catalog\"");
        assertThat(order("dune")).contains("\"catalog\"");
    }

    @Test void theOtherPagesStayFast() throws Exception {
        orders.close();
        run("--spring.http.clients.read-timeout=5s");        // Here, no time limit helps
        catalog.delay = Duration.ofMillis(500);
        try (var customers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) customers.submit(() -> order("dune"));
            Thread.sleep(200);
            long start = System.nanoTime();
            send("GET", "/orders/count");
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(1));
        }
        assertThat(catalog.mostAtOnce).hasValueLessThanOrEqualTo(10);
    }

    @Test void aLostAnswerIsNotASecondReservation() throws Exception {
        catalog.loseNextAnswer = true;
        assertThat(send("POST", "/reservations/dune").statusCode()).isEqualTo(201);
        assertThat(catalog.calls).hasValue(2);
        assertThat(catalog.reservations).as("reservations").hasValue(1);
    }

    static class MovingClock extends Clock {
        volatile Instant now = Instant.now();
        @Override public Instant instant() { return now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
    }

    @Configuration static class TestClock {
        @Bean @Primary MovingClock movingClock() { return new MovingClock(); }
    }
}
