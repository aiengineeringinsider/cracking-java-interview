// java examples/ch18/HitRate.java
class Lru<K, V> extends LinkedHashMap<K, V> {
    final int size;
    Lru(int size) { super(16, 0.75f, true); this.size = size; }
    @Override protected boolean removeEldestEntry(Map.Entry<K, V> old) { return size() > size; }
}

/** One million requests for 100,000 books. Book 1 is the most popular one, then book 2. */
long hits(int size) {
    var cache = new Lru<Integer, Boolean>(size);
    var random = new Random(42);
    int hits = 0;
    for (int i = 0; i < 1_000_000; i++) {
        int book = (int) Math.pow(100_000, random.nextDouble());
        if (cache.get(book) != null) hits++;
        else cache.put(book, true);
    }
    return Math.round(hits / 10_000.0);
}

void main() {
    for (int size : new int[] {100, 1_000, 10_000, 100_000})
        IO.println(size + " books in the cache: " + hits(size) + " percent");
}
// => 100 books in the cache: 25 percent
// => 1000 books in the cache: 48 percent
// => 10000 books in the cache: 72 percent
// => 100000 books in the cache: 92 percent
