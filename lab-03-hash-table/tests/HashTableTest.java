package lab03;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.*;

class HashTableTest {
    /** All keys go into one bucket. */
    record Clash(int id) {
        @Override public int hashCode() { return 7; }
    }

    private final HashTable<Object, Integer> table = new HashTable<>();

    @Test void storesAndReplaces() {
        assertNull(table.put("a", 1));
        assertEquals(1, table.put("a", 2));
        assertEquals(2, table.get("a"));
        assertEquals(1, table.size());
        assertNull(table.get("b"));
    }

    @Test void acceptsNullKeysAndNullValues() {
        table.put(null, 5);
        table.put("empty", null);
        assertEquals(5, table.get(null));
        assertNull(table.get("empty"));
        assertTrue(table.containsKey("empty"));
        assertFalse(table.containsKey("other"));
    }

    @Test void keepsKeysThatClash() {
        for (int i = 0; i < 50; i++) table.put(new Clash(i), i);
        for (int i = 0; i < 50; i++) assertEquals(i, table.get(new Clash(i)));
    }

    @Test void removesTheFirstTheMiddleAndTheLastNode() {
        for (int i = 0; i < 3; i++) table.put(new Clash(i), i);
        for (int i : new int[] {1, 0, 2}) assertEquals(i, table.remove(new Clash(i)));
        assertEquals(0, table.size());
        assertNull(table.remove(new Clash(0)));
    }

    @Test void growsAtThreeQuarters() {
        for (int i = 0; i < 12; i++) table.put(i, i);
        assertEquals(16, table.capacity());
        table.put(12, 12);
        assertEquals(32, table.capacity());
        for (int i = 0; i < 13; i++) assertEquals(i, table.get(i));
    }

    @Test void replacingAValueDoesNotGrowTheTable() {
        for (int i = 0; i < 12; i++) table.put(i, i);
        for (int i = 0; i < 100; i++) table.put(3, i);
        assertEquals(16, table.capacity());
    }

    @Test void acceptsNegativeHashCodes() {
        table.put(Integer.MIN_VALUE, 1);
        table.put(-17, 2);
        assertEquals(1, table.get(Integer.MIN_VALUE));
        assertEquals(2, table.get(-17));
    }

    @Test void agreesWithHashMapAfterRandomWork() {
        var random = new Random(42);
        var expected = new HashMap<Object, Integer>();
        for (int i = 0; i < 100_000; i++) {
            int key = random.nextInt(5_000);
            if (random.nextInt(3) == 0) assertEquals(expected.remove(key), table.remove(key));
            else assertEquals(expected.put(key, i), table.put(key, i));
        }
        var actual = new HashMap<Object, Integer>();
        table.forEach(actual::put);
        assertEquals(expected, actual);
        assertEquals(expected.size(), table.size());
    }
}
