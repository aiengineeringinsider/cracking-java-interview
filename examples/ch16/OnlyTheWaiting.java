// java examples/ch16/OnlyTheWaiting.java
import com.sun.net.httpserver.HttpServer;
import java.net.http.*;

void main() throws Exception {
    var working = new AtomicInteger();
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    server.createContext("/", exchange -> {
        working.incrementAndGet();
        try { Thread.sleep(2_000); } catch (InterruptedException e) { return; }        // A slow query
        working.decrementAndGet();
    });
    server.start();

    var client = HttpClient.newHttpClient();
    var url = URI.create("http://localhost:" + server.getAddress().getPort());
    var request = HttpRequest.newBuilder(url).timeout(Duration.ofMillis(100)).build();
    for (int i = 0; i < 5; i++)
        try {
            client.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (HttpTimeoutException e) {
            IO.println("The client stops waiting. The server works on " + working);
        }
    // => The client stops waiting. The server works on 1
    // => The client stops waiting. The server works on 2
    // => The client stops waiting. The server works on 3
    // => The client stops waiting. The server works on 4
    // => The client stops waiting. The server works on 5
    server.stop(0);
    System.exit(0);
}
