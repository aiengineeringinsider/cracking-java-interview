package shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
public class Catalog {
    public static void main(String[] args) { SpringApplication.run(Catalog.class, args); }

    @GetMapping("/books/{isbn}")
    String book(@PathVariable String isbn) throws InterruptedException {
        Thread.sleep(200);                                     // A slow request, still open at the stop
        return "Dune, 9.99 (version " + System.getenv().getOrDefault("VERSION", "1") + ")";
    }
}
