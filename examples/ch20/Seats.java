// java @target/lab-18 examples/ch20/Seats.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

JdbcClient db;

/** Keeps a seat for ten minutes, if it is free or if the time of the other customer is over. */
boolean hold(int seat, String customer) {
    return db.sql("""
        update seat set holder = :customer, until = now() + interval '10 minutes'
        where id = :seat and not sold and (holder is null or until < now())
        """).param("customer", customer).param("seat", seat).update() == 1;
}

/** After the payment. Works only for the customer who still has the seat. */
boolean buy(int seat, String customer) {
    return db.sql("""
        update seat set sold = true
        where id = :seat and not sold and holder = :customer and until > now()
        """).param("customer", customer).param("seat", seat).update() == 1;
}

void main() throws Exception {
    try (var postgres = new PostgreSQLContainer("postgres:18-alpine")) {
        postgres.start();
        var pool = new HikariDataSource();
        pool.setJdbcUrl(postgres.getJdbcUrl());
        pool.setUsername(postgres.getUsername());
        pool.setPassword(postgres.getPassword());
        db = JdbcClient.create(pool);
        db.sql("""
            create table seat (id int primary key, holder text, until timestamptz, sold boolean not null default false)
            """).update();
        db.sql("insert into seat (id) select n from generate_series(1, 50) n").update();

        var held = new AtomicInteger();
        try (var customers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 1_000; i++) {
                int number = i;
                customers.submit(() -> { if (hold(1 + number % 50, "customer-" + number)) held.incrementAndGet(); });
            }
        }
        IO.println("1000 customers, " + held + " seats");                // => 1000 customers, 50 seats

        hold(1, "anna");                                                  // Nothing: somebody has seat 1
        db.sql("update seat set until = now() - interval '1 second' where id = 1").update();
        IO.println("Anna gets seat 1: " + hold(1, "anna"));              // => Anna gets seat 1: true
        IO.println("The slow customer pays: " + buy(1, "customer-0"));   // => The slow customer pays: false
        IO.println("Anna pays: " + buy(1, "anna"));                      // => Anna pays: true
        pool.close();
    }
}
