// java @target/lab-18 examples/ch21/Q51TwoAdmins.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

record Employee(int id, String city, int version) {}

JdbcClient db;

Employee read(int id) {
    return db.sql("select id, city, version from employee where id = ?").param(id)
        .query(Employee.class).single();
}

/** Writes only if nobody else changed the row since we read it. */
void save(Employee employee, String city) {
    int rows = db.sql("""
        update employee set city = ?, version = version + 1 where id = ? and version = ?
        """).params(city, employee.id(), employee.version()).update();
    if (rows == 0) throw new IllegalStateException(
        "Somebody else changed this employee. The city is now " + read(employee.id()).city());
}

void main() {
    try (var postgres = new PostgreSQLContainer("postgres:18-alpine");
         var pool = new HikariDataSource()) {
        postgres.start();
        pool.setJdbcUrl(postgres.getJdbcUrl());
        pool.setUsername(postgres.getUsername());
        pool.setPassword(postgres.getPassword());
        db = JdbcClient.create(pool);
        db.sql("create table employee (id int primary key, city text, version int default 0)").update();
        db.sql("insert into employee values (7, 'Bonn')").update();

        Employee first = read(7), second = read(7);          // Two admins open the same page
        save(first, "Rome");
        try { save(second, "Oslo"); } catch (IllegalStateException e) { IO.println(e.getMessage()); }
        // => Somebody else changed this employee. The city is now Rome
        save(read(7), "Oslo");
        IO.println(read(7).city());                          // => Oslo
    }
}
