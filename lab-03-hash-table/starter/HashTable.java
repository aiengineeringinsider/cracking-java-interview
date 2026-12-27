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

    public V get(Object key) { throw new UnsupportedOperationException("TODO: get"); }

    public boolean containsKey(Object key) { throw new UnsupportedOperationException("TODO: containsKey"); }

    /** Returns the old value, or null. Doubles the table when it is more than 3/4 full. */
    public V put(K key, V value) { throw new UnsupportedOperationException("TODO: put"); }

    public V remove(Object key) { throw new UnsupportedOperationException("TODO: remove"); }

    public int size() { return size; }

    public int capacity() { return table.length; }

    public void forEach(BiConsumer<? super K, ? super V> action) {
        throw new UnsupportedOperationException("TODO: forEach");
    }
}
