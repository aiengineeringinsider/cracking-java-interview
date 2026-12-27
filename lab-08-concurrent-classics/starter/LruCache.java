package lab08;

/**
 * A cache with a limit. The entry that was not used for the longest time goes away first.
 * Use a HashMap and your own list with links in two directions. Do not use LinkedHashMap.
 */
public final class LruCache<K, V> {
    private final int limit;

    public LruCache(int limit) { this.limit = limit; }

    /** The value, or null. */
    public V get(K key) { throw new UnsupportedOperationException("TODO: get"); }

    public void put(K key, V value) { throw new UnsupportedOperationException("TODO: put"); }

    public int size() { throw new UnsupportedOperationException("TODO: size"); }
}
