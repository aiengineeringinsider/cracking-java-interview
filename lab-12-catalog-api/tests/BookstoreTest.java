package lab12;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)    // A real server and real HTTP
@AutoConfigureRestTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)    // An empty catalog for each test
class BookstoreTest {
    private static final MediaType PROBLEM = MediaType.APPLICATION_PROBLEM_JSON;
    @Autowired private RestTestClient http;

    private static String isbn(int number) { return "978%010d".formatted(number); }

    private RestTestClient.ResponseSpec post(String path, Object body, String... key) {
        var request = http.post().uri(path).contentType(MediaType.APPLICATION_JSON);
        if (key.length > 0) request.header("Idempotency-Key", key[0]);
        return request.body(body).exchange();
    }

    private void addBook(int number) {
        post("/books", new Book(isbn(number), "Book " + number, 1_500, 5)).expectStatus().isCreated();
    }

    @Test void createsABook() {
        post("/books", new Book(isbn(1), "Dune", 1_290, 3)).expectStatus().isCreated()
            .expectHeader().valueEquals("Location", "/books/" + isbn(1));
        http.get().uri("/books/" + isbn(1)).exchange().expectStatus().isOk()
            .expectBody(Book.class).isEqualTo(new Book(isbn(1), "Dune", 1_290, 3));
    }

    @Test void anUnknownBookIsAProblemDetail() {
        http.get().uri("/books/" + isbn(9)).exchange().expectStatus().isNotFound()
            .expectHeader().contentType(PROBLEM).expectBody().jsonPath("$.detail").isEqualTo("no book " + isbn(9));
    }

    @Test void namesEachWrongField() {
        post("/books", Map.of("isbn", "12", "title", " ", "cents", 0, "stock", 1)).expectStatus().isBadRequest()
            .expectHeader().contentType(PROBLEM).expectBody()
            .jsonPath("$.fields.isbn").isEqualTo("must have 13 digits")
            .jsonPath("$.fields.title").exists().jsonPath("$.fields.cents").exists()
            .jsonPath("$.fields.stock").doesNotExist();
    }

    @Test void refusesTheSameBookASecondTime() {
        addBook(1);
        post("/books", new Book(isbn(1), "Other", 1, 1)).expectStatus().isEqualTo(HttpStatus.CONFLICT)
            .expectHeader().contentType(PROBLEM);
        http.get().uri("/books/" + isbn(1)).exchange().expectBody().jsonPath("$.title").isEqualTo("Book 1");
    }

    @Test void givesPagesWithACursor() {
        for (int i = 1; i <= 5; i++) addBook(i * 10);
        var first = page("");
        assertThat(first.items()).extracting(Book::isbn).containsExactly(isbn(10), isbn(20));
        addBook(5);                                            // A new book on the first page
        var second = page(first.next());
        assertThat(second.items()).extracting(Book::isbn).containsExactly(isbn(30), isbn(40));
        var last = page(second.next());
        assertThat(last.items()).extracting(Book::isbn).containsExactly(isbn(50));
        assertThat(last.next()).isNull();
    }

    private Page<Book> page(String after) {
        return http.get().uri("/books?limit=2&after=" + after).exchange().expectStatus().isOk()
            .expectBody(new ParameterizedTypeReference<Page<Book>>() {}).returnResult().getResponseBody();
    }

    @Test void refusesAPageThatIsTooLarge() {
        http.get().uri("/books?limit=100000").exchange().expectStatus().isBadRequest()
            .expectHeader().contentType(PROBLEM);
    }

    @Test void placesAnOrder() {
        addBook(1);
        post("/orders", new NewOrder(isbn(1), 2), "k-1").expectStatus().isCreated()
            .expectBody().jsonPath("$.cents").isEqualTo(3_000);
    }

    @Test void aRetryGetsTheSameOrder() {
        addBook(1);
        var one = post("/orders", new NewOrder(isbn(1), 2), "k-1").expectBody(Order.class).returnResult();
        var two = post("/orders", new NewOrder(isbn(1), 2), "k-1").expectStatus().isCreated()
            .expectBody(Order.class).returnResult();
        assertThat(two.getResponseBody()).isEqualTo(one.getResponseBody());
        assertThat(orders()).hasSize(1);
        post("/orders", new NewOrder(isbn(1), 2), "k-2").expectStatus().isCreated();
        assertThat(orders()).hasSize(2);
    }

    @Test void parallelRetriesMakeOneOrder() throws Exception {
        addBook(1);
        var ids = ConcurrentHashMap.<UUID>newKeySet();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 40; i++)
                pool.submit(() -> ids.add(post("/orders", new NewOrder(isbn(1), 1), "same")
                    .expectBody(Order.class).returnResult().getResponseBody().id()));
        }
        assertThat(ids).hasSize(1);
        assertThat(orders()).hasSize(1);
    }

    private List<Order> orders() {
        return http.get().uri("/orders").exchange().expectBody(new ParameterizedTypeReference<List<Order>>() {})
            .returnResult().getResponseBody();
    }

    @Test void aKeyBelongsToOneRequest() {
        addBook(1);
        post("/orders", new NewOrder(isbn(1), 2), "k-1").expectStatus().isCreated();
        post("/orders", new NewOrder(isbn(1), 3), "k-1").expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(orders()).hasSize(1);
    }

    @Test void anOrderNeedsAKey() {
        addBook(1);
        post("/orders", new NewOrder(isbn(1), 2)).expectStatus().isBadRequest().expectHeader().contentType(PROBLEM);
        assertThat(orders()).isEmpty();
    }

    @Test void aFailedOrderDoesNotBlockTheKey() {
        post("/orders", new NewOrder(isbn(1), 1), "k-1").expectStatus().isNotFound();
        addBook(1);
        post("/orders", new NewOrder(isbn(1), 1), "k-1").expectStatus().isCreated();
    }
}
