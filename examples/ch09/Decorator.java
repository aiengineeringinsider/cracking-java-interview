interface Prices { long cents(String item); }

record Catalog(Map<String, Long> list) implements Prices {
    public long cents(String item) { return list.get(item); }
}
record Discount(Prices inner, int percent) implements Prices {
    public long cents(String item) { return inner.cents(item) * (100 - percent) / 100; }
}
record AtLeast(Prices inner, long minimum) implements Prices {
    public long cents(String item) { return Math.max(minimum, inner.cents(item)); }
}

void main() {
    Prices catalog = new Catalog(Map.of("book", 1_000L, "pen", 100L));
    Prices sale = new AtLeast(new Discount(catalog, 20), 90);
    IO.println(sale.cents("book") + " " + sale.cents("pen"));    // => 800 90

    Prices other = new Discount(new AtLeast(catalog, 90), 20);   // The order is important
    IO.println(other.cents("book") + " " + other.cents("pen"));  // => 800 80
}
