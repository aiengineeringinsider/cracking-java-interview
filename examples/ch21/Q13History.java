// java examples/ch21/Q13History.java
/** Knows the value of each key at each time. */
static class History {
    private final Map<String, TreeMap<Long, String>> values = new HashMap<>();

    void set(String key, String value, long time) {
        values.computeIfAbsent(key, k -> new TreeMap<>()).put(time, value);
    }

    /** The last value that was set at this time or before it, or null. */
    String get(String key, long time) {
        var entry = values.getOrDefault(key, new TreeMap<>()).floorEntry(time);
        return entry == null ? null : entry.getValue();
    }
}

void main() {
    var prices = new History();
    prices.set("dune", "9.99", 100);
    prices.set("dune", "7.99", 200);
    IO.println(prices.get("dune", 150) + " " + prices.get("dune", 200) + " " + prices.get("dune", 50));   // => 9.99 7.99 null
}
