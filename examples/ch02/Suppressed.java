class Connection implements AutoCloseable {
    void send() { throw new IllegalStateException("send failed"); }
    @Override public void close() { throw new IllegalStateException("close failed"); }
}

void main() {
    try (var connection = new Connection()) {
        connection.send();
    } catch (IllegalStateException e) {
        IO.println(e.getMessage());                       // => send failed
        IO.println(e.getSuppressed()[0].getMessage());    // => close failed
    }
    try {
        throw new RuntimeException("order 17 not saved", new IOException("disk full"));
    } catch (RuntimeException e) {
        IO.println(e.getMessage() + ": " + e.getCause().getMessage());
        // => order 17 not saved: disk full
    }
}
