// java @target/lab-18 examples/ch19/Heavy.java
import java.sql.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import io.lettuce.core.RedisClient;

/** A cache does not help against a fast query. It helps against this one. */
double microseconds(int rounds, Callable<Object> work) throws Exception {
    for (int i = 0; i < rounds; i++) work.call();                    // Warm up
    long start = System.nanoTime();
    for (int i = 0; i < rounds; i++) work.call();
    return (System.nanoTime() - start) / 1_000.0 / rounds;
}

void main() throws Exception {
    try (var server = new PostgreSQLContainer("postgres:18-alpine");
         var cache = new GenericContainer<>("redis:8-alpine").withExposedPorts(6379)) {
        server.start();
        cache.start();
        try (var db = DriverManager.getConnection(server.getJdbcUrl(), server.getUsername(), server.getPassword());
             var redis = RedisClient.create("redis://localhost:" + cache.getMappedPort(6379)).connect()) {
            db.createStatement().execute("""
                create table sale as select n as id, (random() * random() * 20000)::int as book
                from generate_series(1, 1000000) n;
                create unique index on sale (id);
                analyze sale""");
            var row = db.prepareStatement("select book from sale where id = 500000");
            var best = db.prepareStatement(
                "select book, count(*) from sale group by book order by 2 desc limit 10");
            redis.sync().set("best", "10 books");
            IO.println("one row by its key:        %,9.0f microseconds".formatted(
                microseconds(2_000, () -> row.executeQuery().next())));
            IO.println("ten best sellers of a million: %,5.0f microseconds".formatted(
                microseconds(20, () -> best.executeQuery().next())));
            IO.println("the same list from Redis:  %,9.0f microseconds".formatted(
                microseconds(2_000, () -> redis.sync().get("best"))));
        }
    }
}
