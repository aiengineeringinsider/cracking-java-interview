void main() {
    var gate = new CountDownLatch(1);
    var pool = new ThreadPoolExecutor(1, 2, 10, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1));
    Callable<Void> slow = () -> { gate.await(); return null; };
    for (int i = 1; i <= 4; i++) {
        try {
            pool.submit(slow);
            IO.println(i + ": threads " + pool.getPoolSize()
                + ", waiting " + pool.getQueue().size());
        } catch (RejectedExecutionException e) {
            IO.println(i + ": rejected");
        }
    }
    // => 1: threads 1, waiting 0
    // => 2: threads 1, waiting 1
    // => 3: threads 2, waiting 1
    // => 4: rejected
    gate.countDown();
    pool.close();
}
