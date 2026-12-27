package lab16;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Only HTTP. */
@Component
class CatalogClient {
    private final RestClient http;

    CatalogClient(RestClient.Builder builder, @Value("${catalog.url}") String url) {
        this.http = builder.baseUrl(url).build();
    }

    Book book(String isbn) {
        return http.get().uri("/books/{isbn}", isbn).retrieve().body(Book.class);
    }

    void reserve(String isbn, String key) {
        http.post().uri("/reservations/{isbn}", isbn).header("Idempotency-Key", key)
            .retrieve().toBodilessEntity();
    }
}
