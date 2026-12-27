static class Settings {
    static final AtomicInteger made = new AtomicInteger();
    private static volatile Settings instance;         // Without volatile, this is a defect
    private Settings() { made.incrementAndGet(); }

    static Settings get() {
        var now = instance;                            // One read for the usual case
        if (now == null) {
            synchronized (Settings.class) {
                now = instance;                        // Look again: now with the lock
                if (now == null) instance = now = new Settings();
            }
        }
        return now;
    }
}

static class Shorter {                                 // Class loading does the same work
    private static class Holder { static final Shorter INSTANCE = new Shorter(); }
    static Shorter get() { return Holder.INSTANCE; }
}

void main() {
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
        for (int i = 0; i < 1_000; i++) pool.submit(Settings::get);
    }
    IO.println(Settings.made.get());                   // => 1
    IO.println(Shorter.get() == Shorter.get());        // => true
}
