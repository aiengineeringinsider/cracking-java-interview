package lab03;

import java.util.*;
import java.util.function.BiConsumer;

/** A hash table with linked buckets. The number of buckets is always a power of 2. */
public final class HashTable<K, V> {
    private static final class Node<K, V> {
        final int hash; final K key; V value; Node<K, V> next;
        Node(int hash, K key, V value, Node<K, V> next) {
            this.hash = hash; this.key = key; this.value = value; this.next = next;
        }
    }

    private Node<K, V>[] table = newTable(16);
    private int size;

    @SuppressWarnings("unchecked")            // Java has no generic arrays
    private static <K, V> Node<K, V>[] newTable(int capacity) {
        return (Node<K, V>[]) new Node<?, ?>[capacity];
    }

    private static int spread(Object key) {
        int h = Objects.hashCode(key);        // 0 for null
        return h ^ (h >>> 16);
    }

    private Node<K, V> find(int hash, Object key) {
        for (var n = table[hash & (table.length - 1)]; n != null; n = n.next)
            if (n.hash == hash && Objects.equals(n.key, key)) return n;
        return null;
    }

    public V get(Object key) {
        var node = find(spread(key), key);
        return node == null ? null : node.value;
    }

    public boolean containsKey(Object key) { return find(spread(key), key) != null; }

    /** Returns the old value, or null. */
    public V put(K key, V value) {
        int hash = spread(key);
        var node = find(hash, key);
        if (node != null) {
            V old = node.value;
            node.value = value;
            return old;
        }
        int i = hash & (table.length - 1);
        table[i] = new Node<>(hash, key, value, table[i]);
        if (++size > table.length * 3L / 4) resize();
        return null;
    }

    public V remove(Object key) {
        int hash = spread(key);
        int i = hash & (table.length - 1);
        Node<K, V> before = null;
        for (var n = table[i]; n != null; before = n, n = n.next) {
            if (n.hash != hash || !Objects.equals(n.key, key)) continue;
            if (before == null) table[i] = n.next; else before.next = n.next;
            size--;
            return n.value;
        }
        return null;
    }

    private void resize() {
        var old = table;
        table = newTable(old.length * 2);
        for (var head : old) {
            for (var n = head; n != null; ) {
                var next = n.next;            // Save it before the link changes
                int i = n.hash & (table.length - 1);
                n.next = table[i];
                table[i] = n;
                n = next;
            }
        }
    }

    public int size() { return size; }

    public int capacity() { return table.length; }

    public void forEach(BiConsumer<? super K, ? super V> action) {
        for (var head : table)
            for (var n = head; n != null; n = n.next) action.accept(n.key, n.value);
    }
}
