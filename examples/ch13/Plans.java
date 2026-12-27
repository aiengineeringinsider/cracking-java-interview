// java @target/lab-13 examples/ch13/Plans.java
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

void main() {
    var source = new SingleConnectionDataSource("jdbc:tc:postgresql:18-alpine:///shop", true);
    var db = JdbcClient.create(source);
    db.sql("""
        create table orders as
        select n as id, n % 5000 as customer, date '2026-01-01' + n % 365 as day
        from generate_series(1, 300000) n""").update();
    String mine = "select * from orders where customer = 42 and day >= '2026-06-01'";
    plan(db, "no index          ", mine);              // => no index           Seq Scan
    db.sql("create index on orders (customer, day)").update();
    db.sql("analyze orders").update();
    plan(db, "customer and day  ", mine);              // => customer and day   Index Scan
    plan(db, "only the day      ", "select * from orders where day = '2026-06-01'");
    // => only the day       Seq Scan
    plan(db, "a function        ", "select * from orders where customer + 0 = 42");
    // => a function         Seq Scan
    source.destroy();
}

void plan(JdbcClient db, String name, String query) {
    var plan = String.join(" ", db.sql("explain " + query).query(String.class).list());
    IO.println(name + " " + (plan.contains("Seq Scan") ? "Seq Scan" : plan.contains("Index Scan")
        ? "Index Scan" : plan));
}
