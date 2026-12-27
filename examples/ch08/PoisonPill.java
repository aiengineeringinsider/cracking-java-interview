static final String END = new String("END");           // One special object

void main() throws InterruptedException {
    var queue = new ArrayBlockingQueue<String>(2);
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
        pool.submit(() -> {
            for (var item = queue.take(); item != END; item = queue.take())
                IO.print("work on " + item + ", ");
            IO.println("stop");
            return null;
        });
        for (var item : List.of("a", "b", "c", END)) queue.put(item);   // Waits if it is full
    }
    // => work on a, work on b, work on c, stop
}
