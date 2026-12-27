record Sale(String city, String item, int cents) {}

void main() {
    var sales = List.of(new Sale("Oslo", "book", 900),
        new Sale("Rome", "pen", 200), new Sale("Oslo", "pen", 250));

    IO.println(sales.stream().collect(Collectors.groupingBy(Sale::city, TreeMap::new,
        Collectors.summingInt(Sale::cents))));       // => {Oslo=1150, Rome=200}

    IO.println(sales.stream().sorted(Comparator.comparingInt(Sale::cents).reversed())
        .map(Sale::item).distinct().toList());       // => [book, pen]
    try {
        sales.stream().collect(Collectors.toMap(Sale::city, Sale::cents));
    } catch (IllegalStateException e) {
        IO.println(e.getMessage());
        // => Duplicate key Oslo (attempted merging values 900 and 250)
    }
}
