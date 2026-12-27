package lab15.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class CatalogClient {
    private final RestClient http;

    /** The builder comes from Spring Boot. It sends the trace ID and has the time limits. */
    CatalogClient(RestClient.Builder builder, @Value("${catalog.url}") String url) {
        this.http = builder.baseUrl(url).build();
    }

    Book book(String isbn) {
        return http.get().uri("/books/{isbn}", isbn).retrieve().body(Book.class);
    }
}
