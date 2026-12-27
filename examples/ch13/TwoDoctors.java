// java @target/lab-13 examples/ch13/TwoDoctors.java
// At least one doctor must stay. The two change different rows, and thus nobody waits.
import java.sql.*;

static final String URL = "jdbc:tc:postgresql:18-alpine:///shop";

Connection open(int level) throws SQLException {
    var connection = DriverManager.getConnection(URL);
    connection.setAutoCommit(false);
    connection.setTransactionIsolation(level);
    return connection;
}

int onDuty(Connection c) throws SQLException {
    try (var rows = c.createStatement().executeQuery("select count(*) from doctor where duty")) {
        rows.next();
        return rows.getInt(1);
    }
}

void goHome(Connection c, String name, int seen) throws SQLException {
    if (seen > 1)                                      // Somebody else stays, or so it looks
        c.createStatement().executeUpdate(
            "update doctor set duty = false where name = '" + name + "'");
    c.commit();
}

String evening(int level) throws SQLException {
    try (var setup = DriverManager.getConnection(URL);
         var ana = open(level); var ben = open(level)) {
        setup.createStatement().execute("""
            drop table if exists doctor;
            create table doctor (name text primary key, duty boolean);
            insert into doctor values ('Ana', true), ('Ben', true)""");
        int a = onDuty(ana), b = onDuty(ben);          // The two see 2
        goHome(ana, "Ana", a);
        try { goHome(ben, "Ben", b); }
        catch (SQLException e) { return "Ben gets the error " + e.getSQLState(); }
        return onDuty(setup) + " doctors";
    }
}

void main() throws SQLException {
    IO.println(evening(Connection.TRANSACTION_READ_COMMITTED));        // => 0 doctors
    IO.println(evening(Connection.TRANSACTION_REPEATABLE_READ));       // => 0 doctors
    IO.println(evening(Connection.TRANSACTION_SERIALIZABLE));  // => Ben gets the error 40001
}
