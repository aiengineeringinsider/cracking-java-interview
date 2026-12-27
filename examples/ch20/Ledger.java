// java @target/lab-18 examples/ch20/Ledger.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

static final String TABLES = """
    create table account (name text primary key, cents bigint not null check (cents >= 0));
    create table transfer (id uuid primary key, at timestamptz not null default now());
    create table entry (
        transfer uuid   not null references transfer,
        account  text   not null references account,
        cents    bigint not null
    );
    insert into account values ('anna', 10000), ('ben', 10000), ('shop', 0);
    """;

JdbcClient db;
TransactionTemplate transaction;

/** Moves money. With the same id, it happens only one time. */
boolean transfer(UUID id, String from, String to, long cents) {
    return transaction.execute(status -> {
        if (db.sql("insert into transfer (id) values (?) on conflict do nothing")
                .param(id).update() == 0)
            return true;                                         // We did this already
        db.sql("select 1 from account where name in (?, ?) order by name for update")
            .params(from, to).query().listOfRows();              // Always the same order
        if (db.sql("update account set cents = cents - ? where name = ? and cents >= ?")
                .params(cents, from, cents).update() == 0) {
            status.setRollbackOnly();
            return false;                                        // Not enough money
        }
        db.sql("update account set cents = cents + ? where name = ?").params(cents, to).update();
        db.sql("insert into entry values (?, ?, ?), (?, ?, ?)")
            .params(id, from, -cents, id, to, cents).update();
        return true;
    });
}

long number(String sql) { return db.sql(sql).query(Long.class).single(); }

void main() throws Exception {
    try (var postgres = new PostgreSQLContainer("postgres:18-alpine")) {
        postgres.start();
        var pool = new HikariDataSource();
        pool.setJdbcUrl(postgres.getJdbcUrl());
        pool.setUsername(postgres.getUsername());
        pool.setPassword(postgres.getPassword());
        db = JdbcClient.create(pool);
        transaction = new TransactionTemplate(new JdbcTransactionManager(pool));
        db.sql(TABLES).update();

        try (var customers = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 500; i++) {
                var id = UUID.randomUUID();
                String from = i % 2 == 0 ? "anna" : "ben", to = i % 2 == 0 ? "ben" : "anna";
                for (int tries = 0; tries < 2; tries++)                   // Each request arrives two times
                    customers.submit(() -> transfer(id, from, to, 10));
            }
            for (int i = 0; i < 500; i++) customers.submit(() -> transfer(UUID.randomUUID(), "anna", "shop", 100));
        }
        IO.println("sum of all entries: " + number("select sum(cents) from entry"));  // => sum of all entries: 0
        IO.println("money in the system: " + number("select sum(cents) from account"));  // => money in the system: 20000
        IO.println("smallest account: " + (number("select min(cents) from account") >= 0));  // => smallest account: true
        IO.println("transfers of 10 cents: " + number("select count(*) from entry where cents = 10"));  // => transfers of 10 cents: 500
        pool.close();
    }
}
