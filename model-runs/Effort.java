// java @target/lab-22 model-runs/Effort.java [address] [model]
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import tools.jackson.databind.json.JsonMapper;

record Question(String text, String answer) {}

/** The same questions with and without thinking: how many are correct, and what does it cost? */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/qwen3:1.7b-q4_K_M";
    var questions = List.of(
        new Question("A service gets 300 requests per second. Each one needs a database connection for 20 ms. "
            + "How many connections are busy on average?", "6"),
        new Question("A pool has 8 threads. Each task needs 40 ms. How many tasks per second at most?", "200"),
        new Question("An outbox has 1000 rows. The relay sends 100 rows, and then the broker confirms 90 of them. "
            + "The relay deletes only confirmed rows. How many rows stay?", "910"),
        new Question("In Java, what is the value of (byte) 200?", "-56"),
        new Question("In Java, what is the value of -7 % 3?", "-1"),
        new Question("A LinkedHashMap in access order holds at most 2 entries and removes the eldest. "
            + "I call put(1), put(2), get(1), put(3). Which key is gone?", "2"));
    var json = JsonMapper.shared();
    for (boolean thinking : List.of(false, true)) {
        int correct = 0, tokens = 0;
        long start = System.nanoTime();
        for (var q : questions) {
            String body = json.writeValueAsString(Map.of("model", name, "temperature", 0, "max_tokens", 2_000,
                "chat_template_kwargs", Map.of("enable_thinking", thinking),
                "messages", List.of(Map.of("role", "user", "content",
                    q.text() + " Answer with the number only."))));
            var request = HttpRequest.newBuilder(URI.create(address + "/chat/completions"))
                .timeout(Duration.ofMinutes(30)).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            var answer = json.readTree(HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString()).body());
            String text = answer.at("/choices/0/message/content").asString("").strip();
            tokens += answer.at("/usage/completion_tokens").asInt();
            var numbers = Pattern.compile("-?\\d+").matcher(text.replace(",", "")).results()
                .map(MatchResult::group).toList();                          // The last number is the answer
            boolean good = !numbers.isEmpty() && numbers.getLast().equals(q.answer());
            if (good) correct++;
            IO.println("  thinking " + thinking + ", expected " + q.answer() + ": "
                + (good ? "correct" : "wrong, " + (numbers.isEmpty() ? "no answer" : numbers.getLast()))
                + ", " + answer.at("/usage/completion_tokens").asInt() + " tokens");
        }
        IO.println("thinking %s: %d of %d correct, %,d tokens, %d seconds".formatted(thinking, correct,
            questions.size(), tokens, (System.nanoTime() - start) / 1_000_000_000));
    }
}
