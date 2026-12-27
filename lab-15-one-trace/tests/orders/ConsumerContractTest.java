package lab15.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

/** The orders understand this answer. It is the same file that the catalog promises. */
@RestClientTest(CatalogClient.class)
@TestPropertySource(properties = "catalog.url=http://catalog")
class ConsumerContractTest {
    @Autowired private CatalogClient catalog;
    @Autowired private MockRestServiceServer server;

    @Test void theOrdersUnderstandTheContract() {
        var contract = new ClassPathResource("/book-contract.json");
        server.expect(requestTo("http://catalog/books/9780441172719"))
            .andRespond(withSuccess(contract, MediaType.APPLICATION_JSON));
        assertThat(catalog.book("9780441172719")).isEqualTo(new Book("9780441172719", 999));
    }
}
