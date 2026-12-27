package lab15;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.*;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.micrometer.core.instrument.MeterRegistry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import lab15.catalog.CatalogApp;
import lab15.orders.Order;
import lab15.orders.OrdersApp;
import org.junit.jupiter.api.*;
import org.slf4j.LoggerFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.web.client.RestClient;

/** Starts the two services on free ports. As in production, they meet only in the network. */
class TwoServicesTest {
    private static final InMemorySpanExporter SPANS = InMemorySpanExporter.create();
    private static final ListAppender<ILoggingEvent> LINES = new ListAppender<>() {
        @Override protected void append(ILoggingEvent line) {
            line.prepareForDeferredProcessing();           // Reads the trace ID in this thread
            super.append(line);
        }
    };
    private static ConfigurableApplicationContext catalog, orders;

    @BeforeAll static void start() {
        catalog = run(CatalogApp.class, "catalog", SPANS);
        orders = run(OrdersApp.class, "orders", SPANS,
            "--catalog.url=http://localhost:" + port(catalog));
        var logger = (Logger) LoggerFactory.getLogger("lab15");
        logger.setLevel(Level.INFO);
        logger.setAdditive(false);                         // Into the list, not on the screen
        logger.addAppender(LINES);
        LINES.start();
    }

    @AfterAll static void stop() {
        orders.close();
        catalog.close();
    }

    static ConfigurableApplicationContext run(Class<?> app, String name, SpanExporter spans,
            String... more) {
        var arguments = new ArrayList<>(List.of(more));
        arguments.addAll(List.of("--spring.config.name=" + name, "--server.port=0"));
        return new SpringApplicationBuilder(app)
            .initializers(context -> ((GenericApplicationContext) context)
                .registerBean("memory", SpanExporter.class, () -> spans))
            .run(arguments.toArray(String[]::new));
    }

    static int port(ConfigurableApplicationContext app) {
        return app.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }

    private static Order place() {
        return RestClient.create("http://localhost:" + port(orders)).post()
            .uri("/orders/9780441172719").retrieve().body(Order.class);
    }

    /** The spans that started after this time. A server closes its span after the answer: wait. */
    private static List<SpanData> spansAfter(long nanos) throws InterruptedException {
        List<SpanData> spans = List.of();
        for (int i = 0; i < 50 && spans.size() < 3; i++) {
            Thread.sleep(20);
            for (var app : List.of(orders, catalog))
                app.getBean(SdkTracerProvider.class).forceFlush().join(5, TimeUnit.SECONDS);
            spans = SPANS.getFinishedSpanItems().stream()
                .filter(span -> span.getStartEpochNanos() >= nanos).toList();
        }
        return spans;
    }

    @Test void theOrderHasThePriceOfTheCatalog() {
        assertThat(place().cents()).isEqualTo(999);
    }

    @Test void oneOrderIsOneTrace() throws InterruptedException {
        long start = System.currentTimeMillis() * 1_000_000;
        place();
        var spans = spansAfter(start);
        spans.stream().filter(span -> !span.getParentSpanContext().isValid())
            .forEach(root -> print(root, spans, ""));
        assertThat(spans).hasSize(3);                              // Server, client, server
        assertThat(spans).extracting(SpanData::getTraceId).as("trace IDs")
            .containsOnly(spans.getFirst().getTraceId());
    }

    @Test void theLogsOfTheTwoServicesHaveTheSameTraceId() {
        LINES.list.clear();
        place();
        assertThat(LINES.list).hasSize(2);
        var ids = LINES.list.stream().map(line -> line.getMDCPropertyMap().get("traceId")).toList();
        assertThat(ids).doesNotContainNull().containsOnly(ids.getFirst());
    }

    @Test void fiftyOrdersDoNotMakeFiftyTimeSeries() {
        for (int i = 0; i < 50; i++) place();
        var series = orders.getBean(MeterRegistry.class).find("orders").meters();
        assertThat(series).as("time series").hasSizeLessThan(5);
    }

    private static void print(SpanData span, List<SpanData> all, String indent) {
        System.out.printf("%-8s %-40s %4d ms%n",
            span.getResource().getAttribute(AttributeKey.stringKey("service.name")),
            indent + span.getName(),
            (span.getEndEpochNanos() - span.getStartEpochNanos()) / 1_000_000);
        all.stream().filter(child -> child.getParentSpanId().equals(span.getSpanId()))
            .forEach(child -> print(child, all, indent + "  "));
    }
}
