package lab16;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.ConcurrencyLimit.ThrottlePolicy;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Only HTTP. The time limits come from application.yml. */
@Component
class CatalogClient {
    private final RestClient http;

    CatalogClient(RestClient.Builder builder, @Value("${catalog.url}") String url) {
        this.http = builder.baseUrl(url).build();
    }

    /** At most 10 threads wait for the catalog. The next one gets an exception at once. */
    @ConcurrencyLimit(limit = 10, policy = ThrottlePolicy.REJECT)
    Book book(String isbn) {
        return http.get().uri("/books/{isbn}", isbn).retrieve().body(Book.class);
    }

    /** With the same key, the catalog knows that it is the same reservation. */
    void reserve(String isbn, String key) {
        http.post().uri("/reservations/{isbn}", isbn).header("Idempotency-Key", key)
            .retrieve().toBodilessEntity();
    }
}
