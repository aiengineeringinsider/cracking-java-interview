package lab08;

import java.util.*;

/** A cache with a limit. The entry that was not used for the longest time goes away first. */
public final class LruCache<K, V> {
    private static final class Node<K, V> {
        K key; V value;
        Node<K, V> before = this, after = this;       // Alone, a node is a ring of one
    }

    private final Map<K, Node<K, V>> nodes = new HashMap<>();
    private final Node<K, V> ring = new Node<>();     // after: the newest, before: the oldest
    private final int limit;

    public LruCache(int limit) { this.limit = limit; }

    /** The value, or null. A read changes the order, thus it needs the lock too. */
    public synchronized V get(K key) {
        var node = nodes.get(key);
        if (node == null) return null;
        moveToFront(node);
        return node.value;
    }

    public synchronized void put(K key, V value) {
        var node = nodes.get(key);
        if (node == null) {
            if (nodes.size() == limit) nodes.remove(unlink(ring.before).key);
            node = new Node<>();
            node.key = key;
            nodes.put(key, node);
        }
        node.value = value;
        moveToFront(node);
    }

    public synchronized int size() { return nodes.size(); }

    private Node<K, V> unlink(Node<K, V> node) {
        node.before.after = node.after;
        node.after.before = node.before;
        return node;
    }

    private void moveToFront(Node<K, V> node) {
        unlink(node);
        node.before = ring;
        node.after = ring.after;
        ring.after.before = node;
        ring.after = node;
    }
}
