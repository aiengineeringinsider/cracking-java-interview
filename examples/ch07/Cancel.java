void main() throws Exception {
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
        var stopped = new CountDownLatch(1);
        var slow = pool.submit(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                IO.println("the task stops");              // => the task stops
                stopped.countDown();
            }
        });
        try {
            slow.get(50, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            slow.cancel(true);                             // true: interrupt the thread
        }
        stopped.await();
        IO.println(slow.state());                          // => CANCELLED
    }
}
