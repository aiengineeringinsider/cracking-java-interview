package lab22;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A real model behind the API that most servers for open models have: /v1/chat/completions. */
public class HttpModel implements Model {
    private final JsonMapper json = JsonMapper.shared();
    private final HttpClient http = HttpClient.newHttpClient();
    private final URI address;
    private final String name;
    public final List<JsonNode> usage = new ArrayList<>();     // The tokens of each call

    public HttpModel(String address, String name) {
        this.address = URI.create(address + "/chat/completions");
        this.name = name;
    }

    @Override public Message answer(List<Message> conversation, Collection<Tool> tools) {
        var body = new LinkedHashMap<String, Object>();
        body.put("model", name);
        body.put("temperature", 0);
        body.put("max_tokens", 1_000);                         // A model can write in a circle
        body.put("parallel_tool_calls", false);                // One step, one result, the next step
        body.put("chat_template_kwargs", Map.of("enable_thinking", false));
        body.put("tools", tools.stream().map(this::describe).toList());
        body.put("messages", conversation.stream().map(this::write).toList());
        try {
            var request = HttpRequest.newBuilder(address).timeout(Duration.ofMinutes(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new IllegalStateException(response.body());
            var root = json.readTree(response.body());
            usage.add(root.get("usage"));
            return read(root.at("/choices/0/message"));
        } catch (IOException e) {
            throw new IllegalStateException("The model does not answer", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private Map<String, Object> describe(Tool tool) {
        var parameters = new LinkedHashMap<String, Object>();
        tool.parameters().forEach(p -> parameters.put(p, Map.of("type", "string")));
        var schema = new LinkedHashMap<String, Object>();
        schema.put("type", "object");
        schema.put("properties", parameters);
        schema.put("required", tool.parameters());
        var function = new LinkedHashMap<String, Object>();
        function.put("name", tool.name());
        function.put("description", tool.description());
        function.put("parameters", schema);
        return new LinkedHashMap<>(Map.of("type", "function", "function", function));
    }

    private Map<String, Object> write(Message m) {
        var map = new LinkedHashMap<String, Object>();
        map.put("role", m.role());
        map.put("content", m.text());
        if (m.callId() != null) map.put("tool_call_id", m.callId());
        if (!m.calls().isEmpty()) map.put("tool_calls", m.calls().stream().map(c -> Map.of("id", c.id(),
            "type", "function", "function", Map.of("name", c.tool(),
                "arguments", json.writeValueAsString(c.arguments())))).toList());
        return map;
    }

    private Message read(JsonNode message) {
        var calls = new ArrayList<Message.Call>();
        for (var call : message.path("tool_calls")) {
            var arguments = new LinkedHashMap<String, String>();
            json.readTree(call.at("/function/arguments").asString()).properties()
                .forEach(p -> arguments.put(p.getKey(), p.getValue().asString()));
            calls.add(new Message.Call(call.get("id").asString(), call.at("/function/name").asString(), arguments));
        }
        return Message.assistant(message.path("content").asString(""), calls.toArray(Message.Call[]::new));
    }
}
