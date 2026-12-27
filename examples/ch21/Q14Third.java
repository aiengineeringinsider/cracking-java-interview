// java examples/ch21/Q14Third.java
record Mountain(String name, int meters) {}

/** The heap holds the k largest ones, and the smallest of them is on top. */
Optional<Mountain> largest(List<Mountain> mountains, int k) {
    var heap = new PriorityQueue<>(Comparator.comparingInt(Mountain::meters));
    for (var mountain : mountains) {
        heap.add(mountain);
        if (heap.size() > k) heap.poll();
    }
    return heap.size() < k ? Optional.empty() : Optional.of(heap.peek());
}

void main() {
    var mountains = List.of(new Mountain("Lhotse", 8516), new Mountain("Everest", 8849),
        new Mountain("Kangchenjunga", 8586), new Mountain("K2", 8611));
    IO.println(largest(mountains, 3).orElseThrow().name());                   // => Kangchenjunga
    IO.println(largest(mountains, 5).isEmpty());                              // => true
}
