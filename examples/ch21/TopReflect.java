// java examples/ch21/TopReflect.java
static final class Settings {
    private static final Settings ONLY = new Settings();
    private Settings() {}
    static Settings get() { return ONLY; }
}

static final class Guarded {
    private static Guarded only;
    private Guarded() { if (only != null) throw new IllegalStateException("use get()"); }
    static synchronized Guarded get() { return only == null ? only = new Guarded() : only; }
}

enum Config { ONLY }

/** Calls the private constructor, although the compiler does not permit it. */
String secondObject(Class<?> type, Object... values) {
    try {
        var constructor = type.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        return "a second object: " + (constructor.newInstance(values) != null);
    } catch (ReflectiveOperationException | IllegalArgumentException e) {
        String message = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
        return "refused: " + message.split(" enum")[0];
    }
}

void main() {
    Settings.get();
    IO.println(secondObject(Settings.class));              // => a second object: true
    IO.println(secondObject(Guarded.class));               // => a second object: true
    Guarded.get();
    IO.println(secondObject(Guarded.class));               // => refused: use get()
    IO.println(secondObject(Config.class, "TWO", 1));  // => refused: Cannot reflectively create
}
