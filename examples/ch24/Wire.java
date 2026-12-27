// java @target/lab-24 examples/ch24/Wire.java
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.openai.*;
import org.springframework.ai.tool.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A server in place of the model. It shows what Spring AI sends. */
final List<JsonNode> requests = new ArrayList<>();

static class Shop {
    @Tool(description = "Status of one order")
    String status(@ToolParam(description = "Number of the order") String number,
            ToolContext context) {
        return number + " of " + context.getContext().get("customer") + ": SHIPPED";
    }
}

void main() throws Exception {
    var answers = new ArrayDeque<>(List.of(
        "{\"role\":\"assistant\",\"tool_calls\":[{\"id\":\"c1\",\"type\":\"function\","
            + "\"function\":{\"name\":\"status\",\"arguments\":\"{\\\"arg0\\\":\\\"1002\\\"}\"}}]}",
        "{\"role\":\"assistant\",\"content\":\"It is on its way.\"}"));
    var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.createContext("/", call -> {
        requests.add(JsonMapper.shared().readTree(call.getRequestBody().readAllBytes()));
        byte[] body = ("{\"id\":\"1\",\"object\":\"chat.completion\",\"created\":1,\"model\":\"m\",\"choices\":"
            + "[{\"index\":0,\"finish_reason\":\"stop\",\"message\":" + answers.poll() + "}]}").getBytes();
        call.getResponseHeaders().add("Content-Type", "application/json");
        call.sendResponseHeaders(200, body.length);
        call.getResponseBody().write(body);
        call.close();
    });
    server.start();

    var options = OpenAiChatOptions.builder().model("m").apiKey("none")
        .baseUrl("http://localhost:" + server.getAddress().getPort() + "/v1").build();
    var client = ChatClient.create(OpenAiChatModel.builder().options(options).build());

    // part: the call
    String answer = client.prompt()
        .system("You help the customers of a bookstore.")
        .user("Where is my order 1002?")
        .tools(new Shop())
        .toolContext(Map.of("customer", "anna"))
        .call().content();
    IO.println(answer);                                         // => It is on its way.

    IO.println(requests.size());                                // => 2
    show(requests.get(0).at("/messages"));
    // => system: You help the customers of a bookstore.
    // => user: Where is my order 1002?
    IO.println(requests.get(0).at("/tools/0/function/parameters/properties"));
    // => {"arg0":{"type":"string","description":"Number of the order"}}
    show(requests.get(1).at("/messages"));
    // => system: You help the customers of a bookstore.
    // => user: Where is my order 1002?
    // => assistant wants status {"arg0":"1002"}
    // => tool: 1002 of anna: SHIPPED
    // end
    server.stop(0);
}

void show(JsonNode messages) {
    for (var message : messages) {
        var call = message.at("/tool_calls/0/function");
        IO.println(message.at("/role").asString() + (call.isMissingNode() ? ": " + text(message.at("/content"))
            : " wants " + call.at("/name").asString() + " " + call.at("/arguments").asString()));
    }
}

String text(JsonNode content) { return content.isArray() ? content.at("/0/text").asString() : content.asString(); }
