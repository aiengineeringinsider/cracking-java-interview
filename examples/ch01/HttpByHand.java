import com.sun.net.httpserver.HttpServer;

void main() throws IOException {
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/books/7", call -> {
        byte[] body = "Effective Java".getBytes();
        call.sendResponseHeaders(200, body.length);
        call.getResponseBody().write(body);
        call.close();
    });
    server.start();

    // part: no library, only text over a connection
    try (var connection = new Socket("localhost", server.getAddress().getPort())) {
        connection.getOutputStream().write("""
            GET /books/7 HTTP/1.1
            Host: localhost
            Connection: close

            """.replace("\n", "\r\n").getBytes());
        var answer = new String(connection.getInputStream().readAllBytes()).split("\r\n");
        IO.println(answer[0]);                                 // => HTTP/1.1 200 OK
        IO.println(answer[answer.length - 1]);                 // => Effective Java
    }
    // end
    server.stop(0);
}
