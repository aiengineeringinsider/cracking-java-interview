package lab16;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** A catalog for the tests. It can be broken or slow, and it counts what arrives. */
class StubCatalog implements AutoCloseable {
    final AtomicInteger calls = new AtomicInteger(), waiting = new AtomicInteger(),
        mostAtOnce = new AtomicInteger(), reservations = new AtomicInteger();
    volatile boolean broken, loseNextAnswer;
    volatile int failNext;
    volatile Duration delay = Duration.ZERO;
    private final Set<String> keys = ConcurrentHashMap.newKeySet();
    private final HttpServer server;

    StubCatalog() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/books/", this::book);
        server.createContext("/reservations/", this::reservation);
        server.start();
    }

    String url() { return "http://localhost:" + server.getAddress().getPort(); }

    private void book(HttpExchange http) throws IOException {
        calls.incrementAndGet();
        mostAtOnce.accumulateAndGet(waiting.incrementAndGet(), Math::max);
        try {
            Thread.sleep(delay);
            String isbn = http.getRequestURI().getPath().substring("/books/".length());
            if (broken || failNext > 0) { failNext--; answer(http, 503, ""); }
            else if (isbn.equals("unknown")) answer(http, 404, "");
            else answer(http, 200, "{\"isbn\":\"%s\",\"cents\":999}".formatted(isbn));
        } catch (InterruptedException e) {
            throw new IOException(e);
        } finally {
            waiting.decrementAndGet();
        }
    }

    /** Does the work one time for each key. The answer can get lost after the work. */
    private void reservation(HttpExchange http) throws IOException {
        calls.incrementAndGet();
        if (keys.add(http.getRequestHeaders().getFirst("Idempotency-Key"))) reservations.incrementAndGet();
        if (loseNextAnswer) { loseNextAnswer = false; http.close(); }
        else answer(http, 201, "");
    }

    private static void answer(HttpExchange http, int status, String json) throws IOException {
        http.getResponseHeaders().add("Content-Type", "application/json");
        http.sendResponseHeaders(status, json.isEmpty() ? -1 : json.length());
        http.getResponseBody().write(json.getBytes());
        http.close();
    }

    @Override public void close() { server.stop(0); }
}
