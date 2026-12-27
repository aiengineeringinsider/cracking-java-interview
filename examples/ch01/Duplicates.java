record Charge(String card, long cents, long second) {}

/** True if a card has two charges with the same amount in 60 seconds. */
boolean hasRepeat(List<Charge> charges) {
    record Key(String card, long cents) {}
    var last = new HashMap<Key, Long>();                  // Key -> last time
    for (var c : charges) {                               // Sorted by time
        Long before = last.put(new Key(c.card(), c.cents()), c.second());
        if (before != null && c.second() - before <= 60) return true;
    }
    return false;
}

void main() {
    var first = new Charge("A", 500, 0);
    IO.println(hasRepeat(List.of()));                                  // => false
    IO.println(hasRepeat(List.of(first, new Charge("A", 500, 60))));   // => true
    IO.println(hasRepeat(List.of(first, new Charge("A", 500, 61))));   // => false
    IO.println(hasRepeat(List.of(first, new Charge("B", 500, 10))));   // => false
}
