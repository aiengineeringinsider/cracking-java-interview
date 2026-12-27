// java --enable-preview --source 25 examples/ch07/Scope.java
void main() throws InterruptedException {
    try (var scope = StructuredTaskScope.open()) {
        var price = scope.fork(() -> "12 euros");      // Each task gets a virtual thread
        var stock = scope.fork(() -> 7);
        scope.join();                                  // Waits, and throws if a task failed
        IO.println(price.get() + ", stock " + stock.get());   // => 12 euros, stock 7
    }
}
