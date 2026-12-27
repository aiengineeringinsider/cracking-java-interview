void main() {
    var source = new ArrayList<>(List.of("a"));
    var view = Collections.unmodifiableList(source);
    var copy = List.copyOf(source);
    source.add("b");
    IO.println(view + " " + copy);              // => [a, b] [a]

    var prices = new TreeMap<>(Map.of(10, "low", 20, "mid", 30, "high"));
    IO.println(prices.floorEntry(25));          // => 20=mid
    IO.println(prices.headMap(20, true));       // => {10=low, 20=mid}
    IO.println(prices.reversed().firstKey());   // => 30
}
