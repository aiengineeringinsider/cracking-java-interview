package lab14;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.*;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.MountableFile;

/** Real tokens from a real Keycloak. The first start needs time, because Docker loads the image. */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class KeycloakTest {
    @Container private static final GenericContainer<?> KEYCLOAK =
        new GenericContainer<>("quay.io/keycloak/keycloak:26.4")
        .withCopyFileToContainer(MountableFile.forClasspathResource("bookstore-realm.json"),
            "/opt/keycloak/data/import/bookstore-realm.json")
        .withCommand("start-dev", "--import-realm").withExposedPorts(8080)
        .waitingFor(Wait.forHttp("/realms/bookstore").withStartupTimeout(Duration.ofMinutes(4)));

    private static String issuer() {
        return "http://" + KEYCLOAK.getHost() + ":" + KEYCLOAK.getMappedPort(8080)
            + "/realms/bookstore";
    }

    @DynamicPropertySource static void settings(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", KeycloakTest::issuer);
    }

    @Autowired private RestTestClient http;

    private static String token(String user) throws Exception {
        return Login.token(issuer(), "bookstore-web", user, user + "-test");
    }

    private RestTestClient.ResponseSpec get(String path, String token) {
        return http.get().uri(path).headers(headers -> headers.setBearerAuth(token)).exchange();
    }

    private Order place(String token) {
        return http.post().uri("/orders").headers(headers -> headers.setBearerAuth(token))
            .contentType(MediaType.APPLICATION_JSON).body(new NewOrder("9780441172719")).exchange()
            .expectStatus().isCreated().expectBody(Order.class).returnResult().getResponseBody();
    }

    @Test void theOwnerComesFromTheToken() throws Exception {
        String ana = token("ana");
        var order = place(ana);
        assertThat(order.customer()).isEqualTo("ana");
        get("/orders/" + order.id(), ana).expectStatus().isOk()
            .expectBody(Order.class).isEqualTo(order);
    }

    @Test void aStrangerDoesNotFindTheOrder() throws Exception {
        var order = place(token("ana"));
        get("/orders/" + order.id(), token("ben")).expectStatus().isNotFound();
    }

    @Test void onlyTheAdministratorSeesAllOrders() throws Exception {
        get("/admin/orders", token("ana")).expectStatus().isForbidden();
        get("/admin/orders", token("eva")).expectStatus().isOk();
    }

    @Test void aTokenForADifferentApplicationIsRefused() throws Exception {
        String other = Login.token(issuer(), "other-app", "ana", "ana-test");
        get("/orders/" + UUID.randomUUID(), other).expectStatus().isUnauthorized();
    }

    @Test void aChangedTokenIsRefused() throws Exception {
        String[] parts = token("ana").split("\\.");
        String claims = new String(Base64.getUrlDecoder().decode(parts[1]));      // Not secret
        assertThat(claims).contains("\"preferred_username\":\"ana\"").contains("CUSTOMER");
        String forged = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(claims.replace("CUSTOMER", "ADMIN").getBytes());
        get("/admin/orders", parts[0] + "." + forged + "." + parts[2])
            .expectStatus().isUnauthorized();
    }
}
