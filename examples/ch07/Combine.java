String call(String answer, int millis) {
    LockSupport.parkNanos(millis * 1_000_000L);  // A slow network
    return answer;
}

void main() {
    try (var pool = Executors.newFixedThreadPool(3)) {
        var price = CompletableFuture.supplyAsync(() -> call("12 euros", 50), pool);
        var stock = CompletableFuture.supplyAsync(() -> Integer.parseInt("none"), pool)
            .exceptionally(error -> 0);
        var stars = CompletableFuture.supplyAsync(() -> call("4.5", 1_000), pool)
            .completeOnTimeout("no reviews", 200, TimeUnit.MILLISECONDS);

        var page = price.thenCombine(stock, (p, s) -> p + ", stock " + s)
            .thenCombine(stars, (text, s) -> text + ", " + s);
        IO.println(page.join());                 // => 12 euros, stock 0, no reviews
    }
}
