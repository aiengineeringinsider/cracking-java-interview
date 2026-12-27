package lab15.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class CatalogClient {
    private final RestClient http;

    /** TODO: this client knows nothing about traces, time limits, and tests. */
    CatalogClient(@Value("${catalog.url}") String url) {
        this.http = RestClient.create(url);
    }

    Book book(String isbn) {
        return http.get().uri("/books/{isbn}", isbn).retrieve().body(Book.class);
    }
}
