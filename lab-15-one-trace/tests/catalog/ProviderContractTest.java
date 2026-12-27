package lab15.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** The catalog promises this answer. */
@WebMvcTest
class ProviderContractTest {
    @Autowired private MockMvcTester mvc;

    @Test void theCatalogAnswersAsInTheContract() {
        assertThat(mvc.get().uri("/books/9780441172719")).hasStatusOk()
            .bodyJson().isStrictlyEqualTo(new ClassPathResource("/book-contract.json"));
    }
}
