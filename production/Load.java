// java Load.java <address> <seconds>     20 clients, a new connection for each request
import java.net.URI;
import java.net.http.*;
import java.util.concurrent.atomic.AtomicInteger;

void main(String[] args) throws Exception {
    System.setProperty("jdk.httpclient.keepalive.timeout", "0");
    var request = HttpRequest.newBuilder(URI.create(args[0])).timeout(Duration.ofSeconds(5)).build();
    long end = System.nanoTime() + Integer.parseInt(args[1]) * 1_000_000_000L;
    var good = new AtomicInteger();
    var errors = new ConcurrentHashMap<String, AtomicInteger>();
    try (var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
         var clients = Executors.newVirtualThreadPerTaskExecutor()) {
        for (int i = 0; i < 20; i++) clients.submit(() -> {
            while (System.nanoTime() < end) {
                try {
                    var answer = http.send(request, HttpResponse.BodyHandlers.ofString());
                    if (answer.statusCode() == 200) { good.incrementAndGet(); continue; }
                    errors.computeIfAbsent("status " + answer.statusCode(), k -> new AtomicInteger()).incrementAndGet();
                } catch (IOException e) {
                    String name = e.getClass().getSimpleName();
                    errors.computeIfAbsent(name, k -> new AtomicInteger()).incrementAndGet();
                }
            }
            return null;
        });
    }
    IO.println(good + " good, errors: " + errors);
}
