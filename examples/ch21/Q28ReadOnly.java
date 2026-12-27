// java examples/ch21/Q28ReadOnly.java
void main() {
    var books = new ArrayList<>(List.of("Dune"));
    List<String> view = Collections.unmodifiableList(books), copy = List.copyOf(books);
    books.add("Emma");
    IO.println(view + " " + copy);                           // => [Dune, Emma] [Dune]
    try { view.add("It"); } catch (UnsupportedOperationException e) { IO.println(0); } // => 0
}
