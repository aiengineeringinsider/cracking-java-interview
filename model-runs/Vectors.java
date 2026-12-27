// java @target/lab-22 model-runs/Vectors.java [address] [model]
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import tools.jackson.databind.json.JsonMapper;

/** Turns sentences into vectors, and writes them to examples/ch22/vectors.txt. */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/embeddinggemma:q8_0";
    var json = JsonMapper.shared();
    var lines = new ArrayList<String>();
    for (var text : Files.readAllLines(Path.of("examples/ch22/sentences.txt"))) {
        boolean question = text.startsWith("? ");
        String plain = question ? text.substring(2) : text;           // The model was trained with these two starts
        String input = question ? "task: search result | query: " + plain : "title: none | text: " + plain;
        var request = HttpRequest.newBuilder(URI.create(address + "/embeddings"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(Map.of("model", name, "input", input))))
            .build();
        var vector = json.readTree(HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
            .body()).at("/data/0/embedding");
        var numbers = new StringJoiner(" ");
        for (int i = 0; i < vector.size(); i++) numbers.add(String.format(Locale.ROOT, "%.3f", vector.get(i).asDouble()));
        lines.add(text + "\t" + numbers);
        IO.println(vector.size() + " numbers for: " + plain);
    }
    Files.write(Path.of("examples/ch22/vectors.txt"), lines);
}
