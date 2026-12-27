record Order(String id, List<String> items) {
    Order {                                       // Compact constructor
        if (id.isBlank()) throw new IllegalArgumentException("id is blank");
        items = List.copyOf(items);               // Defensive copy
    }
    Order with(String item) {                     // A new object, no change
        var next = new ArrayList<>(items);
        next.add(item);
        return new Order(id, next);
    }
}

void main() {
    var source = new ArrayList<>(List.of("book"));
    var order = new Order("o-1", source);
    source.add("pen");                            // Does not reach the order
    IO.println(order);              // => Order[id=o-1, items=[book]]
    IO.println(order.with("cup"));  // => Order[id=o-1, items=[book, cup]]
    IO.println(order.equals(new Order("o-1", List.of("book"))));   // => true
}
