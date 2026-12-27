// java @target/lab-18 examples/ch19/Numbers.java
import com.sun.net.httpserver.HttpServer;
import io.lettuce.core.RedisClient;
import java.net.http.*;
import java.sql.DriverManager;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

record Book(String isbn, String title, long cents) {}

/** Runs the work often, throws the first half away, and prints the middle value. */
void measure(String name, int rounds, Callable<?> work) throws Exception {
    long[] times = new long[rounds];
    for (int i = 0; i < 2 * rounds; i++) {
        long start = System.nanoTime();
        if (work.call() == null) throw new IllegalStateException(name);
        times[i % rounds] = System.nanoTime() - start;
    }
    Arrays.sort(times);
    IO.println(String.format(Locale.ROOT, "%-34s %8.1f microseconds", name, times[rounds / 2] / 1_000.0));
}

void main() throws Exception {
    var books = IntStream.range(0, 1_000_000).boxed()
        .collect(Collectors.toMap(i -> "book-" + i, i -> new Book("book-" + i, "Dune", i)));
    var random = new Random(42);
    var json = new JsonMapper();
    measure("One value from a large HashMap", 100_000, () -> books.get("book-" + random.nextInt(1_000_000)));
    measure("A small object to JSON", 100_000, () -> json.writeValueAsString(books.get("book-7")));
    measure("Start a virtual thread and wait", 20_000, () -> { Thread.ofVirtual().start(() -> {}).join(); return 1; });
    measure("Start a platform thread and wait", 5_000, () -> { Thread.ofPlatform().start(() -> {}).join(); return 1; });

    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/", exchange -> { exchange.sendResponseHeaders(204, -1); exchange.close(); });
    server.start();
    var http = HttpClient.newHttpClient();
    var request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.getAddress().getPort())).build();
    measure("HTTP on the same machine", 5_000, () -> http.send(request, HttpResponse.BodyHandlers.discarding()));
    server.stop(0);

    try (var redis = new GenericContainer<>("redis:8-alpine").withExposedPorts(6379);
         var postgres = new PostgreSQLContainer("postgres:18-alpine").withCommand("postgres")) {
        // Without the last call, Testcontainers turns fsync off, and a commit costs nothing
        redis.start();
        postgres.start();
        try (var client = RedisClient.create("redis://" + redis.getHost() + ":" + redis.getMappedPort(6379));
             var connection = client.connect()) {
            connection.sync().set("book", json.writeValueAsString(books.get("book-7")));
            measure("One value from Redis", 5_000, () -> connection.sync().get("book"));
        }
        try (var db = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {
            db.createStatement().execute("create table book as select n id, 'Dune' title from generate_series(1, 1000000) n");
            db.createStatement().execute("alter table book add primary key (id)");
            var select = db.prepareStatement("select title from book where id = ?");
            measure("One row of a million, by its key", 5_000, () -> {
                select.setInt(1, 1 + random.nextInt(1_000_000));
                try (var row = select.executeQuery()) { return row.next(); }
            });
            var insert = db.prepareStatement("insert into book select max(id) + 1, 'Emma' from book");
            measure("One insert with a commit", 2_000, () -> insert.executeUpdate());
        }
    }
}
