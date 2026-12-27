// java @target/lab-18 examples/ch20/Chat.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

JdbcClient db;

/** The row of the conversation gives the next number. Two senders wait for each other here. */
long send(int conversation, String text) {
    return db.sql("""
        with next as (update conversation set last = last + 1 where id = :id returning last)
        insert into message (conversation, number, text) select :id, last, :text from next
        returning number
        """).param("id", conversation).param("text", text).query(Long.class).single();
}

/** Everything that this phone does not have yet. */
List<Long> after(int conversation, long number) {
    return db.sql("""
        select number from message where conversation = ? and number > ?
        order by number limit 100
        """).params(conversation, number).query(Long.class).list();
}

void main() throws Exception {
    try (var postgres = new PostgreSQLContainer("postgres:18-alpine")) {
        postgres.start();
        var pool = new HikariDataSource();
        pool.setJdbcUrl(postgres.getJdbcUrl());
        pool.setUsername(postgres.getUsername());
        pool.setPassword(postgres.getPassword());
        db = JdbcClient.create(pool);
        db.sql("create table conversation (id int primary key, last bigint not null default 0)").update();
        db.sql("""
            create table message (conversation int, number bigint, text text not null,
                                  primary key (conversation, number))
            """).update();
        db.sql("insert into conversation (id) values (7)").update();

        try (var people = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 200; i++) { int n = i; people.submit(() -> send(7, "hello " + n)); }
        }
        var first = after(7, 0);
        var rest = after(7, first.getLast());
        IO.println(first.getFirst() + " to " + first.getLast());          // => 1 to 100
        IO.println(rest.getFirst() + " to " + rest.getLast());            // => 101 to 200
        IO.println("nothing is missing: " + (first.size() + rest.size() == 200));  // => nothing is missing: true
        pool.close();
    }
}
