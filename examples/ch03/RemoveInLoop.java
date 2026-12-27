void main() {
    var stock = new ArrayList<>(List.of(5, 0, 7, 0, 3));
    try {
        for (Integer n : stock) if (n == 0) stock.remove(n);
    } catch (ConcurrentModificationException e) {
        IO.println("changed during the loop");     // => changed during the loop
    }
    stock.removeIf(n -> n == 0);
    IO.println(stock);                             // => [5, 7, 3]

    var ids = new ArrayList<>(List.of(10, 20, 1));
    ids.remove(1);                                 // Index 1
    ids.remove(Integer.valueOf(1));                // Value 1
    IO.println(ids);                               // => [10]
}
