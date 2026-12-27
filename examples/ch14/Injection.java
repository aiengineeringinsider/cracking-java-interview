// java @target/lab-13 examples/ch14/Injection.java
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

void main() {
    var source = new SingleConnectionDataSource("jdbc:tc:postgresql:18-alpine:///shop", true);
    var db = JdbcClient.create(source);
    db.sql("create table orders (id int, customer text)").update();
    db.sql("insert into orders values (1, 'ana'), (2, 'ben'), (3, 'cleo')").update();

    // part: the same input, two ways
    String input = "x' or '1'='1";
    var glued = db.sql("select id from orders where customer = '" + input + "'");
    IO.println(glued.query(Integer.class).list());                         // => [1, 2, 3]

    var safe = db.sql("select id from orders where customer = ?").param(input);
    IO.println(safe.query(Integer.class).list());                          // => []

    var columns = Map.of("newest", "id desc", "customer", "customer");
    String order = columns.getOrDefault("id; drop table orders", "id");    // Not from the input
    IO.println(db.sql("select id from orders order by " + order).query(Integer.class).list());
    // => [1, 2, 3]
    // end
    source.destroy();
}
