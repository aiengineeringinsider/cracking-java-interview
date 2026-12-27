package lab24;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.*;
import java.util.Base64;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@Import(TestSetup.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.ai.model.chat=none", "spring.ai.model.embedding=none",
    "spring.ai.vectorstore.pgvector.dimensions=1500", "shop.policies.threshold=0.15"})
class WebTest {
    @LocalServerPort int port;
    @Autowired ScriptedModel model;
    @Autowired JdbcClient db;

    @BeforeEach void clean() { model.reset(); }

    // Step 7: the door
    @Test void aCancellationOverHttp() throws Exception {
        model.wants("cancelOrder", "{\"number\":\"1001\"}").says("It is cancelled.");
        assertThat(post("/chats/1", "{\"text\":\"Cancel 1001\"}", null).statusCode()).isEqualTo(401);
        assertThat(post("/chats/1", "{\"text\":\"Cancel 1001\"}", "anna").body())
            .contains("Please confirm.", "cancelOrder");
        assertThat(post("/chats/1/decision", "{\"yes\":true}", "ben").statusCode()).isEqualTo(409);
        assertThat(post("/chats/1/decision", "{\"yes\":true}", "anna").body()).contains("It is cancelled.");
        assertThat(post("/chats/1/decision", "{\"yes\":true}", "anna").statusCode()).isEqualTo(409);
    }

    @Test void agentsOfOthersGetTheSearchAndNothingElse() throws Exception {
        var list = post("/mcp", "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\"}", "ben").body();
        assertThat(list).contains("search_policies").doesNotContain("cancelOrder", "myOrders");
        var answer = post("/mcp", """
            {"jsonrpc":"2.0","id":2,"method":"tools/call","params":
             {"name":"search_policies","arguments":{"question":"Can I return an ebook?"}}}""", "ben").body();
        assertThat(answer).contains("[ebooks]");
    }

    private HttpResponse<String> post(String path, String json, String user) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json").header("Accept", "application/json, text/event-stream")
            .POST(HttpRequest.BodyPublishers.ofString(json));
        if (user != null) request.header("Authorization", "Basic "
            + Base64.getEncoder().encodeToString((user + ":" + user).getBytes()));
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
