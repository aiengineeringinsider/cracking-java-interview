// java @target/lab-13 examples/ch13/SecondConnection.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;

HikariDataSource pool(int size) {
    var config = new HikariConfig();
    config.setJdbcUrl("jdbc:tc:postgresql:18-alpine:///shop");
    config.setMaximumPoolSize(size);
    config.setConnectionTimeout(1_000);                // Wait one second for a connection
    var pool = new HikariDataSource(config);
    JdbcClient.create(pool).sql("create table if not exists log (text varchar)").update();
    return pool;
}

String placeOrder(HikariDataSource pool) {
    var db = JdbcClient.create(pool);
    var manager = new JdbcTransactionManager(pool);
    var order = new TransactionTemplate(manager);
    var audit = new TransactionTemplate(manager);
    audit.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    try {
        order.executeWithoutResult(status -> {
            db.sql("insert into log values ('order')").update();
            audit.executeWithoutResult(_ ->
                db.sql("insert into log values ('audit')").update());
            status.setRollbackOnly();                  // The order fails, the audit stays
        });
        return db.sql("select text from log").query(String.class).list().toString();
    } catch (CannotCreateTransactionException e) { return "no second connection"; }
}

void main() {
    try (var two = pool(2); var one = pool(1)) {
        IO.println(placeOrder(two));                   // => [audit]
        IO.println(placeOrder(one));                   // => no second connection
    }
}
