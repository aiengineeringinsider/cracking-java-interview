// java @target/lab-12 examples/ch12/OneFile.java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

record Book(String isbn, String title) {}

@RestController @EnableAutoConfiguration static class Shop {
    @GetMapping("/books/{isbn}")
    Book book(@PathVariable("isbn") String isbn) {
        if (isbn.equals("1")) return new Book(isbn, "Dune");
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no book " + isbn);
    }
}

void main() {
    try (var spring = SpringApplication.run(Shop.class, "--server.port=0",
            "--spring.mvc.problemdetails.enabled=true")) {             // Port 0: any free port
        var port = spring.getEnvironment().getProperty("local.server.port");
        var http = RestClient.builder().baseUrl("http://localhost:" + port)
            .defaultStatusHandler(status -> true, (_, _) -> {}).build();     // Show errors too
        IO.println(http.get().uri("/books/1").retrieve().body(String.class));
        // => {"isbn":"1","title":"Dune"}
        IO.println(http.get().uri("/books/7").retrieve().body(String.class));
        // => {"detail":"no book 7","status":404,"title":"Not Found"}
    }
}
