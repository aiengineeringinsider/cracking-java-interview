import com.sun.net.httpserver.HttpServer;
import java.net.http.*;

HttpClient client = HttpClient.newHttpClient();
URI address;

/** The time of one request in milliseconds, from the moment when the user wanted it. */
long request(long wanted) throws Exception {
    client.send(HttpRequest.newBuilder(address).build(), HttpResponse.BodyHandlers.discarding());
    return (System.nanoTime() - wanted) / 1_000_000;
}

long p99(List<Future<Long>> times) throws Exception {
    var all = new ArrayList<Long>();
    for (var time : times) all.add(time.get());
    Collections.sort(all);
    return all.get(all.size() * 99 / 100);
}

void main() throws Exception {
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    var two = Executors.newFixedThreadPool(2);                 // 20 ms for each: 100 per second
    server.setExecutor(two);
    server.createContext("/", call -> {
        try { Thread.sleep(20); } catch (InterruptedException e) { return; }
        call.sendResponseHeaders(204, -1);
        call.close();
    });
    server.start();
    address = URI.create("http://localhost:" + server.getAddress().getPort() + "/");
    client.send(HttpRequest.newBuilder(address).build(), HttpResponse.BodyHandlers.discarding());

    // part: the same server, two tests
    try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
        var waiting = Collections.synchronizedList(new ArrayList<Future<Long>>());
        for (int user = 0; user < 4; user++)                   // Test 1: four users who wait
            waiting.add(threads.submit(() -> {
                long slowest = 0;
                for (int i = 0; i < 75; i++)
                    slowest = Math.max(slowest, request(System.nanoTime()));
                return slowest;
            }));
        long closed = p99(waiting);

        var arriving = new ArrayList<Future<Long>>();          // Test 2: 150 arrive per second
        for (int i = 0; i < 300; i++) {
            long now = System.nanoTime();
            arriving.add(threads.submit(() -> request(now)));
            Thread.sleep(Duration.ofNanos(1_000_000_000 / 150));
        }
        long open = p99(arriving);
        // end
        System.err.println("closed " + closed + " ms, open " + open + " ms");
        IO.println("Slower: " + (open > 5 * closed));          // => Slower: true
    }
    server.stop(0);
    two.shutdown();
}
