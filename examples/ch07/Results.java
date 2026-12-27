void main() throws InterruptedException {
    try (var pool = Executors.newFixedThreadPool(2)) {        // close() waits for the tasks
        Future<Integer> good = pool.submit(() -> 40 + 2);
        Future<Integer> bad = pool.submit(() -> Integer.parseInt("x"));
        IO.println(good.get());                               // => 42
        bad.get();
    } catch (ExecutionException e) {
        IO.println(e.getCause().getMessage());                // => For input string: "x"
    }
}
