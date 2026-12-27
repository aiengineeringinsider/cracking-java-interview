package lab20;

import static java.net.http.HttpResponse.BodyHandlers.ofString;
import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;

/** Two gateways, one Redis, and a small order service behind them. */
class GatewayLimitTest {
    private static final GenericContainer<?> redis = new GenericContainer<>("redis:8-alpine").withExposedPorts(6379);
    private static final HttpClient http = HttpClient.newHttpClient();
    private static final List<ConfigurableApplicationContext> gateways = new ArrayList<>();
    private static HttpServer orders;

    @BeforeAll static void start() throws Exception {
        redis.start();
        orders = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        orders.createContext("/orders/", exchange -> {
            byte[] text = ("order " + exchange.getRequestURI().getPath()).getBytes();
            exchange.sendResponseHeaders(200, text.length);
            exchange.getResponseBody().write(text);
            exchange.close();
        });
        orders.start();
        for (int i = 0; i < 2; i++) gateways.add(gateway("--limit.per=1m", "--spring.data.redis.timeout=10s"));
    }

    @AfterAll static void stop() {
        gateways.forEach(ConfigurableApplicationContext::close);
        orders.stop(0);
        redis.stop();
    }

    private static ConfigurableApplicationContext gateway(String... settings) {
        var all = new ArrayList<>(List.of("--server.port=0", "--logging.level.lab20=off",
            "--orders.url=http://localhost:" + orders.getAddress().getPort(),
            "--spring.data.redis.host=" + redis.getHost(), "--spring.data.redis.port=" + redis.getMappedPort(6379)));
        all.addAll(List.of(settings));
        return new SpringApplicationBuilder(GatewayApp.class).run(all.toArray(String[]::new));
    }

    private static HttpResponse<String> get(ConfigurableApplicationContext gateway, String customer) throws Exception {
        String port = gateway.getEnvironment().getProperty("local.server.port");
        var url = URI.create("http://localhost:" + port + "/orders/77");
        return http.send(HttpRequest.newBuilder(url).header("X-Api-Key", customer).build(), ofString());
    }

    private static int status(int gateway, String customer) throws Exception {
        return get(gateways.get(gateway), customer).statusCode();
    }

    @Test void theRequestArrives() throws Exception {
        assertThat(get(gateways.get(0), "anna").body()).isEqualTo("order /orders/77");
    }

    @Test void theSixthRequestMustWait() throws Exception {
        for (int i = 0; i < 5; i++) assertThat(status(0, "ben")).isEqualTo(200);
        var sixth = get(gateways.get(0), "ben");
        assertThat(sixth.statusCode()).isEqualTo(429);
        assertThat(sixth.headers().firstValueAsLong("Retry-After").orElse(-1)).isBetween(1L, 12L);
        assertThat(status(0, "carla")).as("another customer").isEqualTo(200);
    }

    @Test void theTwoGatewaysCountTogether() throws Exception {
        for (int i = 0; i < 5; i++) assertThat(status(i % 2, "dora")).isEqualTo(200);
        assertThat(List.of(status(0, "dora"), status(1, "dora"))).containsOnly(429);
    }

    private static int burst(List<ConfigurableApplicationContext> gateways, String customer) throws Exception {
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var answers = new ArrayList<Future<Integer>>();
            for (int i = 0; i < 100; i++) {
                var gateway = gateways.get(i % 2);
                answers.add(pool.submit(() -> get(gateway, customer).statusCode()));
            }
            int good = 0;
            for (var answer : answers) if (answer.get() == 200) good++;
            return good;
        }
    }

    @Test void aHundredAtTheSameTime() throws Exception {
        assertThat(burst(gateways, "emil")).as("requests that arrived").isEqualTo(5);
    }

    /** Under load, Redis can need more than 100 ms. The gateways must not open for everybody then. */
    @Test void aSlowRedisDoesNotOpenTheGate() throws Exception {
        try (var a = gateway("--limit.per=1m", "--spring.data.redis.timeout=1ms");
             var b = gateway("--limit.per=1m", "--spring.data.redis.timeout=1ms")) {
            assertThat(burst(List.of(a, b), "ida")).as("requests that arrived").isBetween(5, 15);
        }
    }

    @Test void theBucketFillsSlowly() throws Exception {
        try (var fast = gateway("--limit.per=2s")) {             // One token in 400 milliseconds
            while (get(fast, "frida").statusCode() == 200) Thread.onSpinWait();
            Thread.sleep(500);
            assertThat(get(fast, "frida").statusCode()).as("after half a second").isEqualTo(200);
            assertThat(get(fast, "frida").statusCode()).as("directly after it").isEqualTo(429);
        }
    }

    @Test void aCustomerWhoLeftNeedsNoMemory() throws Exception {
        status(0, "gustav");
        String seconds = redis.execInContainer("redis-cli", "ttl", "limit:gustav").getStdout().strip();
        assertThat(Integer.parseInt(seconds)).as("time to live").isBetween(1, 60);
    }

    @Test @Timeout(60) void withoutRedisEachGatewayCountsAlone() throws Exception {
        var docker = DockerClientFactory.lazyClient();
        try (var gateway = gateway("--limit.per=1m")) {
            assertThat(get(gateway, "somebody").statusCode()).isEqualTo(200);
            docker.pauseContainerCmd(redis.getContainerId()).exec();
            try {
                long start = System.nanoTime();
                assertThat(get(gateway, "hanna").statusCode()).isEqualTo(200);
                assertThat((System.nanoTime() - start) / 1_000_000).as("milliseconds").isLessThan(1_000);
                for (int i = 0; i < 4; i++) assertThat(get(gateway, "hanna").statusCode()).isEqualTo(200);
                assertThat(get(gateway, "hanna").statusCode()).isEqualTo(429);
            } finally {
                docker.unpauseContainerCmd(redis.getContainerId()).exec();
            }
        }
    }
}
