// java @target/lab-18 examples/ch20/Tables.java
import java.nio.file.*;
import java.sql.*;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Creates the tables of each design, and asks PostgreSQL which index answers the main query. */
void main() throws Exception {
    try (var server = new PostgreSQLContainer("postgres:18-alpine")) {
        server.start();
        try (var db = DriverManager.getConnection(server.getJdbcUrl(), server.getUsername(), server.getPassword());
             var statement = db.createStatement()) {
            for (var name : List.of("links", "notifications", "feed", "chat", "tickets", "ledger", "jobs")) {
                var parts = Files.readString(Path.of("examples/ch20/sql", name + ".sql")).split("-- main query\n");
                statement.execute("create schema " + name + "; set search_path = " + name);
                statement.execute(parts[0]);
                statement.execute("set enable_seqscan = off");   // The tables are empty here
                var plan = new StringBuilder();
                try (var rows = statement.executeQuery("explain " + parts[1])) {
                    while (rows.next()) plan.append(rows.getString(1)).append('\n');
                }
                var index = Pattern.compile("(?:using|Bitmap Index Scan on) (\\w+)").matcher(plan);
                IO.println(name + ": " + (index.find() ? index.group(1) : "no index"));
            }
        }
    }
    // => links: link_pkey
    // => notifications: channel_setting_pkey
    // => feed: post_author
    // => chat: message_pkey
    // => tickets: seat_pkey
    // => ledger: account_pkey
    // => jobs: job_next
}
