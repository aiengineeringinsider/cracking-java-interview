// java @target/lab-18 examples/ch21/Q58Sql.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

static final String TABLES = """
    create table employee (id int primary key, name text, joined date, boss int, data jsonb);
    insert into employee values
        (1, 'Anna',  '2026-01-15', null, '{"city": "Rome", "skills": ["java", "sql"]}'),
        (2, 'Ben',   '2026-01-20', 1,    '{"city": "Oslo", "skills": ["go"]}'),
        (3, 'Alice', '2026-03-02', 1,    '{"city": "Rome", "skills": ["java"]}'),
        (4, 'Dora',  '2026-03-09', 3,    '{"city": "Bonn"}');
    """;

JdbcClient db;

/** Prints each row of the result on one line. */
void show(String sql) {
    db.sql(sql).query().listOfRows().forEach(row -> IO.println(
        row.values().stream().map(String::valueOf).collect(Collectors.joining(" "))));
}

void main() {
    try (var postgres = new PostgreSQLContainer("postgres:18-alpine");
         var pool = new HikariDataSource()) {
        postgres.start();
        pool.setJdbcUrl(postgres.getJdbcUrl());
        pool.setUsername(postgres.getUsername());
        pool.setPassword(postgres.getPassword());
        db = JdbcClient.create(pool);
        db.sql(TABLES).update();

        // How many people joined in each month? Months without anybody must also be there
        show("""
            select to_char(month, 'YYYY-MM'), count(e.id)
            from generate_series(date '2026-01-01', '2026-03-01', '1 month') month
            left join employee e on e.joined >= month and e.joined < month + interval '1 month'
            group by month order by month
            """);
        // => 2026-01 2
        // => 2026-02 0
        // => 2026-03 2

        // Who has no boss, and who has which one?
        show("""
            select e.name, coalesce(boss.name, 'nobody')
            from employee e left join employee boss on boss.id = e.boss order by e.id
            """);
        // => Anna nobody
        // => Ben Anna
        // => Alice Anna
        // => Dora Alice

        // JSON: a value as text, and "the array contains"
        show("select name from employee where data ->> 'city' = 'Rome' order by id");
        // => Anna
        // => Alice
        show("""
            select name from employee where data @> '{"skills": ["sql"]}'
            """);
        // => Anna

        // Names with A
        show("select count(*) from employee where name like 'A%'");
        // => 2

        // In PostgreSQL, also TRUNCATE can be taken back
        new TransactionTemplate(new JdbcTransactionManager(pool)).executeWithoutResult(status -> {
            db.sql("truncate employee").update();
            status.setRollbackOnly();
        });
        show("select count(*) from employee");
        // => 4

        // Where is a row? Page 0, place 2. After an update, there is a new version at place 5
        show("select ctid from employee where id = 2");
        // => (0,2)
        db.sql("update employee set name = 'Benjamin' where id = 2").update();
        show("select ctid from employee where id = 2");
        // => (0,5)
    }
}
