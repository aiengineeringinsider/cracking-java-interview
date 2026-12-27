class Lru<K, V> extends LinkedHashMap<K, V> {
    private final int limit;
    Lru(int limit) {
        super(16, 0.75f, true);                       // true: order by last use
        this.limit = limit;
    }
    @Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > limit;
    }
}

void main() {
    var cache = new Lru<String, Integer>(2);
    cache.put("a", 1);
    cache.put("b", 2);
    cache.get("a");                                   // "b" is now the oldest
    cache.put("c", 3);
    IO.println(cache.keySet());                       // => [a, c]
}
