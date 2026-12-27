// java @target/lab-13 examples/ch13/SkipScan.java
// The index is (customer, day), and the query has only the day. Can the index help?
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

void main() {
    var source = new SingleConnectionDataSource("jdbc:tc:postgresql:18-alpine:///shop", true);
    var db = JdbcClient.create(source);
    for (int customers : List.of(5, 500, 5_000)) {
        db.sql("drop table if exists orders").update();
        db.sql("""
            create table orders as
            select n as id, n % ? as customer, repeat('x', 60) as text,
                   date '2026-01-01' + (random() * 364)::int as day
            from generate_series(1, 300000) n""").param(customers).update();
        db.sql("create index on orders (customer, day)").update();
        db.sql("vacuum analyze orders").update();
        String query = "explain select * from orders where day = '2026-06-01'";
        var plan = String.join(" ", db.sql(query).query(String.class).list());
        IO.println(customers + " customers: "
            + (plan.contains("Seq Scan") ? "no index" : "index"));
    }
    // => 5 customers: index
    // => 500 customers: index
    // => 5000 customers: no index
    source.destroy();
}
