class Key {
    static int calls = 0;
    final int id; final boolean good;
    Key(int id, boolean good) { this.id = id; this.good = good; }
    @Override public int hashCode() { return good ? id : 1; }
    @Override public boolean equals(Object o) {
        calls++;
        return o instanceof Key k && k.id == id;
    }
}

int equalsCalls(boolean good) {
    var map = new HashMap<Key, Integer>();
    for (int i = 0; i < 1000; i++) map.put(new Key(i, good), i);
    Key.calls = 0;
    for (int i = 0; i < 1000; i++) map.get(new Key(i, good));
    return Key.calls;
}

void main() {
    IO.println(equalsCalls(true));                 // => 1000
    IO.println(equalsCalls(false) > 100_000);      // => true
}
