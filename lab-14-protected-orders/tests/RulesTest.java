package lab14;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** The rules only, with an invented user. No Keycloak, no signature, and thus fast. */
@SpringBootTest
@AutoConfigureMockMvc
class RulesTest {
    @Autowired private MockMvcTester mvc;

    private static RequestPostProcessor as(String user, String role) {
        return jwt().jwt(token -> token.subject(user))
            .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test void everybodyReadsTheBooks() {
        assertThat(mvc.get().uri("/books")).hasStatus(200);
    }

    @Test void anOrderNeedsAToken() {
        assertThat(mvc.get().uri("/orders/" + UUID.randomUUID())).hasStatus(401);
        assertThat(mvc.get().uri("/admin/orders")).hasStatus(401);
    }

    @Test void eachRoleHasItsAddresses() {
        assertThat(mvc.get().uri("/orders/" + UUID.randomUUID()).with(as("ana", "CUSTOMER")))
            .hasStatus(404);
        assertThat(mvc.get().uri("/admin/orders").with(as("ana", "CUSTOMER"))).hasStatus(403);
        assertThat(mvc.get().uri("/admin/orders").with(as("eva", "ADMIN"))).hasStatus(200);
    }

    @Test void anAddressWithoutARuleIsClosed() {
        assertThat(mvc.get().uri("/debug/orders")).hasStatus(401);
        assertThat(mvc.get().uri("/debug/orders").with(as("eva", "ADMIN"))).hasStatus(403);
    }

    @Test void makesNoSession() {
        assertThat(mvc.get().uri("/books")).satisfies(result ->
            assertThat(result.getMvcResult().getRequest().getSession(false)).isNull());
    }
}
