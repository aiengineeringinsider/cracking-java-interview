// java @target/lab-12 examples/ch12/Versions.java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;

record Price(long cents) {}
record PriceWithCurrency(long cents, String currency) {}

@RestController @EnableAutoConfiguration static class Shop {
    @GetMapping(path = "/price", version = "1")
    Price first() { return new Price(1_290); }

    @GetMapping(path = "/price", version = "2+")                       // Version 2 and later
    PriceWithCurrency second() { return new PriceWithCurrency(1_290, "EUR"); }
}

void main() {
    try (var spring = SpringApplication.run(Shop.class, "--server.port=0",
            "--spring.mvc.apiversion.use.header=API-Version",
            "--spring.mvc.apiversion.supported=3")) {
        var http = RestClient.create("http://localhost:"
            + spring.getEnvironment().getProperty("local.server.port"));
        for (var version : List.of("1", "2", "3", "9")) {
            try {
                IO.println(version + " " + http.get().uri("/price")
                    .header("API-Version", version).retrieve().body(String.class));
            } catch (HttpClientErrorException e) {
                IO.println(version + " " + e.getStatusCode());
            }
        }
        // => 1 {"cents":1290}
        // => 2 {"cents":1290,"currency":"EUR"}
        // => 3 {"cents":1290,"currency":"EUR"}
        // => 9 400 BAD_REQUEST
    }
}
