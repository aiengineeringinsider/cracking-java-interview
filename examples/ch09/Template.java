record User(int id, String name) {}

class SmallJdbcTemplate {                            // The fixed steps are here, one time
    <T> List<T> query(String sql, Function<String, T> row) {
        try (var connection = new Connection()) {
            return connection.query(sql).stream().map(row).toList();
        }
    }
}

void main() {
    var jdbc = new SmallJdbcTemplate();
    var users = jdbc.query("select id, name from users", row -> {      // Your step
        var cells = row.split(":");
        return new User(Integer.parseInt(cells[0]), cells[1]);
    });
    // => closed
    IO.println(users);         // => [User[id=1, name=Ana], User[id=2, name=Ben]]
}

class Connection implements AutoCloseable {          // In place of a real database
    List<String> query(String sql) {
        if (sql.isBlank()) throw new IllegalArgumentException("no SQL");
        return List.of("1:Ana", "2:Ben");
    }
    public void close() { IO.println("closed"); }
}
