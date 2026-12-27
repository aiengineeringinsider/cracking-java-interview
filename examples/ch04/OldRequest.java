static final ThreadLocal<String> USER = new ThreadLocal<>();

void main() throws Exception {
    try (var pool = Executors.newFixedThreadPool(1)) {
        pool.submit(() -> USER.set("ana")).get();             // Request 1
        IO.println(pool.submit(() -> USER.get()).get());      // => ana

        pool.submit(() -> {
            USER.set("ben");
            try { /* handle the request */ } finally { USER.remove(); }
        }).get();
        IO.println(pool.submit(() -> USER.get()).get());      // => null
    }
}
