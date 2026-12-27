// java @target/lab-22 model-runs/Cache.java [address] [model]
import java.nio.file.*;
import lab22.*;

/** Sends the same long prompt with the time in the first line, and then with the time in the last line. */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/qwen3:1.7b-q4_K_M";
    String code = Files.readString(Path.of("lab-22-coding-agent/solution/Agent.java"))
        + Files.readString(Path.of("lab-22-coding-agent/solution/Workspace.java"));
    var model = new HttpModel(address, name);
    for (boolean first : List.of(true, false)) {
        for (int i = 1; i <= 3; i++) {
            String time = "Time: 2027-01-04 09:00:0" + i;
            String system = first ? time + "\n" + code : code;
            String question = "What is the value of MAX_RESULT? Answer with the number only."
                + (first ? "" : " (" + time + ")");
            long start = System.nanoTime();
            String answer = model.answer(List.of(Message.system(system), Message.user(question)), List.of()).text();
            var usage = model.usage.getLast();
            IO.println("time in the %s line, call %d: %,d tokens, %,d from the cache, %.1f s, answer %s".formatted(
                first ? "first" : "last", i, usage.get("prompt_tokens").asInt(),
                usage.at("/prompt_tokens_details/cached_tokens").asInt(),
                (System.nanoTime() - start) / 1e9, answer.strip()));
        }
    }
}
