package lab12;

/** The errors of the bookstore. They know nothing about HTTP. */
public final class Problems {
    public static class NotFound extends RuntimeException {
        public NotFound(String message) { super(message); }
    }
    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }
    public static class KeyReused extends RuntimeException {
        public KeyReused(String message) { super(message); }
    }
    private Problems() {}
}
