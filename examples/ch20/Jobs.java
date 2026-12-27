// java @target/lab-18 examples/ch20/Jobs.java
import com.zaxxer.hikari.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

record Job(int id, int ticket) {}

JdbcClient db;

/** Takes jobs that wait, or jobs of a worker that did not finish in time. */
List<Job> take(int count) {
    return db.sql("""
        update job
        set state = 'running', until = now() + interval '1 second', ticket = ticket + 1
        where id in (select id from job
                     where state = 'waiting' or state = 'running' and until < now()
                     order by id limit ? for update skip locked)
        returning id, ticket
        """).param(count).query(Job.class).list();
}

/** Only the worker with the last ticket may finish the job. */
boolean finish(Job job) {
    return db.sql("""
        update job set state = 'done' where id = ? and ticket = ? and state = 'running'
        """).params(job.id(), job.ticket()).update() == 1;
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
            create table job (id int primary key, state text not null default 'waiting',
                              until timestamptz, ticket int not null default 0)
            """).update();
        db.sql("insert into job (id) select n from generate_series(1, 100) n").update();

        var first = take(20);
        first.subList(0, 10).forEach(this::finish);                       // The worker does ten, and then it hangs

        int done = 0;
        for (List<Job> jobs; !(jobs = take(20)).isEmpty(); )
            for (var job : jobs) if (finish(job)) done++;
        IO.println("The second worker did " + done);                      // => The second worker did 80
        Thread.sleep(1_100);
        for (var job : take(20)) if (finish(job)) done++;
        IO.println("One second later: " + done);                          // => One second later: 90
        IO.println("The first worker wakes up: " + finish(first.get(15)));  // => The first worker wakes up: false
        pool.close();
    }
}
