record Book(String title, int year) {}

String titles(List<Book> books) {
    return String.join(" ", books.stream().map(Book::title).toList());
}

void main() {
    var books = new ArrayList<>(List.of(new Book("Cats", 2020),
        new Book("Ants", 2024), new Book("Bees", 2020)));

    books.sort(Comparator.comparingInt(Book::year).reversed().thenComparing(Book::title));
    IO.println(titles(books));                 // => Ants Bees Cats

    books.sort(Comparator.comparingInt(Book::year));   // Equal years keep their order
    IO.println(titles(books));                 // => Bees Cats Ants

    var codes = Arrays.asList("b", null, "a");
    codes.sort(Comparator.nullsLast(Comparator.naturalOrder()));
    IO.println(codes);                         // => [a, b, null]
}
