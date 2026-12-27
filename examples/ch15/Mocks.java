// java @target/lab-15 examples/ch15/Mocks.java
import static org.mockito.Mockito.*;

interface Catalog { int cents(String isbn); }          // Throws an exception for an unknown book

record Orders(Catalog catalog) {
    int total(String isbn, int copies) { return catalog.cents(isbn) * copies; }
}

record FakeCatalog(Map<String, Integer> prices) implements Catalog {   // Small, but correct
    @Override public int cents(String isbn) {
        if (!prices.containsKey(isbn)) throw new NoSuchElementException("no book " + isbn);
        return prices.get(isbn);
    }
}

void main() {
    var mock = mock(Catalog.class);
    when(mock.cents("dune")).thenReturn(999);          // The mock knows only this sentence
    IO.println(new Orders(mock).total("dune", 2));     // => 1998
    IO.println(new Orders(mock).total("emma", 2));     // => 0

    var fake = new FakeCatalog(Map.of("dune", 999));
    try { new Orders(fake).total("emma", 2); }
    catch (NoSuchElementException e) { IO.println(e.getMessage()); }   // => no book emma
}
