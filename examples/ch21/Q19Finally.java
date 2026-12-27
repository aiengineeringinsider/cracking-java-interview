// java examples/ch21/Q19Finally.java
@SuppressWarnings("finally")
int hidden() {
    try { return 25 / 0; }
    finally { return 1; }                                    // The exception is gone
}

int copied() {
    int value = 1;
    try { return value; }
    finally { value = 2; }                                   // Too late: 1 is already the result
}

void main() throws Exception {
    IO.println(hidden() + " " + copied());                   // => 1 1
    AutoCloseable file = () -> { throw new IOException("close"); };
    try (file) {
        throw new IllegalStateException("work");
    } catch (IllegalStateException e) {
        IO.println(e.getMessage() + ", " + e.getSuppressed()[0].getMessage());  // => work, close
    }
}
