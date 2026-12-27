// java examples/ch21/Q06Lru.java
static class Lru<K, V> {
    private class Node { K key; V value; Node before, after; }

    private final int size;
    private final Map<K, Node> nodes = new HashMap<>();
    private final Node ends = new Node();                    // ends.after is the newest one

    Lru(int size) {
        this.size = size;
        ends.before = ends.after = ends;
    }

    V get(K key) {
        Node node = nodes.get(key);
        if (node == null) return null;
        cut(node);
        putFirst(node);
        return node.value;
    }

    void put(K key, V value) {
        Node node = nodes.get(key);
        if (node != null) cut(node);
        else if (nodes.size() == size) { nodes.remove(ends.before.key); cut(ends.before); }
        node = new Node();
        node.key = key;
        node.value = value;
        nodes.put(key, node);
        putFirst(node);
    }

    private void cut(Node node) {
        node.before.after = node.after;
        node.after.before = node.before;
    }

    private void putFirst(Node node) {
        node.after = ends.after;
        node.before = ends;
        ends.after.before = node;
        ends.after = node;
    }
}

void main() {
    var cache = new Lru<String, Integer>(2);
    cache.put("a", 1);
    cache.put("b", 2);
    cache.get("a");
    cache.put("c", 3);                                       // "b" is the oldest one
    IO.println(cache.get("a") + " " + cache.get("b") + " " + cache.get("c"));      // => 1 null 3

    var random = new Random(42);                             // The same as LinkedHashMap, 100,000 times?
    var mine = new Lru<Integer, Integer>(50);
    var other = new LinkedHashMap<Integer, Integer>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Integer> e) { return size() > 50; }
    };
    boolean same = true;
    for (int i = 0; i < 100_000; i++) {
        int key = random.nextInt(100);
        if (random.nextBoolean()) { mine.put(key, i); other.put(key, i); }
        else same &= Objects.equals(mine.get(key), other.get(key));
    }
    IO.println(same);                                        // => true
}
