// java examples/ch21/Q07Order.java
/** Sorts by the position in the given order. Unknown values come last. */
<T> List<T> sort(List<T> values, List<T> order) {
    var position = new HashMap<T, Integer>();
    for (T value : order) position.putIfAbsent(value, position.size());
    return values.stream()
        .sorted(Comparator.comparingInt(v -> position.getOrDefault(v, Integer.MAX_VALUE)))
        .toList();
}

void main() {
    var order = List.of("urgent", "high", "normal");
    IO.println(sort(List.of("normal", "?", "high", "urgent", "high"), order));   // => [urgent, high, high, normal, ?]
}
