int bucket(Object key, int capacity) {
    int h = key.hashCode();
    h = h ^ (h >>> 16);                 // Mix the high bits into the low bits
    return h & (capacity - 1);          // Works because capacity is a power of 2
}

void main() {
    for (var key : List.of("cat", "dog", "owl"))
        IO.println(key + " " + bucket(key, 16) + " " + bucket(key, 32));
    // => cat 7 23
    // => dog 13 29
    // => owl 5 5
}
