// java @target/lab-13 examples/ch13/LastBook.java
import java.sql.*;

static final String URL = "jdbc:tc:postgresql:18-alpine:///shop";      // PostgreSQL in Docker

Connection open(int level) throws SQLException {
    var connection = DriverManager.getConnection(URL);
    connection.setAutoCommit(false);
    connection.setTransactionIsolation(level);
    return connection;
}

int stock(Connection c) throws SQLException {
    try (var rows = c.createStatement().executeQuery("select stock from book")) {
        rows.next();
        return rows.getInt(1);
    }
}

String twoBuyers(int level) throws SQLException {
    try (var setup = DriverManager.getConnection(URL);
         var ana = open(level); var ben = open(level)) {
        setup.createStatement().execute("drop table if exists book; "
            + "create table book (stock int); insert into book values (1)");
        int a = stock(ana), b = stock(ben);                            // The two see 1
        ana.createStatement().executeUpdate("update book set stock = " + (a - 1));
        ana.commit();
        try {
            ben.createStatement().executeUpdate("update book set stock = " + (b - 1));
            ben.commit();
            return "two buyers for one book, stock " + stock(setup);
        } catch (SQLException e) { return e.getSQLState() + " " + e.getMessage(); }
    }
}

void main() throws SQLException {
    IO.println(twoBuyers(Connection.TRANSACTION_READ_COMMITTED));
    // => two buyers for one book, stock 0
    IO.println(twoBuyers(Connection.TRANSACTION_REPEATABLE_READ));
    // => 40001 ERROR: could not serialize access due to concurrent update
}
