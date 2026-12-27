import com.sun.net.httpserver.HttpServer;
import java.net.http.*;

void main() throws Exception {
    byte[] image = new byte[300_000];                          // It stands for a cover of a book
    new Random(1).nextBytes(image);
    IO.println("As text in JSON: " + Base64.getEncoder().encodeToString(image).length());
    // => As text in JSON: 400000

    String tag = "\"cover-7-v1\"";
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/images/7", call -> {
        call.getResponseHeaders().add("ETag", tag);
        call.getResponseHeaders().add("Content-Type", "image/webp");
        if (tag.equals(call.getRequestHeaders().getFirst("If-None-Match"))) call.sendResponseHeaders(304, -1);
        else {
            call.sendResponseHeaders(200, image.length);
            call.getResponseBody().write(image);
        }
        call.close();
    });
    server.start();
    var address = URI.create("http://localhost:" + server.getAddress().getPort() + "/images/7");

    // part: the second time costs nothing
    try (var client = HttpClient.newHttpClient()) {
        var first = client.send(HttpRequest.newBuilder(address).build(),
            HttpResponse.BodyHandlers.ofByteArray());
        IO.println(first.statusCode() + ", " + first.body().length + " bytes");
        // => 200, 300000 bytes

        var again = client.send(HttpRequest.newBuilder(address)
            .header("If-None-Match", first.headers().firstValue("ETag").orElseThrow()).build(),
            HttpResponse.BodyHandlers.ofByteArray());
        IO.println(again.statusCode() + ", " + again.body().length + " bytes");
        // => 304, 0 bytes
    }
    // end
    server.stop(0);
}
