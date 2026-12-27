// java @target/lab-22 model-runs/NextToken.java [address] [model]
import java.net.URI;
import java.net.http.*;
import tools.jackson.databind.json.JsonMapper;

/** Asks a model for the five most probable next tokens after a text. */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/qwen3:1.7b-q4_K_M";
    var json = JsonMapper.shared();
    for (var text : List.of("The capital of France is", "The capital of France is not Rome. It is",
            "In Java, a HashMap permits one null key, but a ConcurrentHashMap permits")) {
        String body = json.writeValueAsString(Map.of("model", name, "prompt", text, "max_tokens", 1,
            "temperature", 0, "logprobs", 5));
        var request = HttpRequest.newBuilder(URI.create(address + "/completions"))
            .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var answer = json.readTree(HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.ofString()).body());
        IO.println(text + " ...");
        for (var token : answer.at("/choices/0/logprobs/content/0/top_logprobs"))
            IO.println("  %5.1f%% \"%s\"".formatted(100 * Math.exp(token.get("logprob").asDouble()),
                token.get("token").asString()));
    }
}
