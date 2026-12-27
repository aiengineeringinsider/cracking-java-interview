class Config {
    static final int LIMIT = 10;                    // A compile-time constant
    static final List<String> NAMES = load();
    static { IO.println("Config is ready"); }
    static List<String> load() { IO.println("load names"); return List.of("a"); }
}

void main() {
    IO.println(Config.LIMIT);            // => 10
    IO.println("before");                // => before
    Config.NAMES.size();
    // => load names
    // => Config is ready
    IO.println("after");                 // => after
}
