// java @target/lab-22 model-runs/Repair.java [address] [model] [reason]
import java.nio.file.*;
import java.time.Instant;
import lab22.*;

/** The agent of Lab 22 with a real model. The model gets a broken project and the text of the tests. */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/qwen3:1.7b-q4_K_M";
    String reason = args.length > 2 ? args[2]
        : "The total ignores the quantity. Three copies must cost three times the price.";
    Path project = Files.createTempDirectory("project");
    try (var files = Files.list(Path.of("lab-22-coding-agent/project"))) {
        for (Path file : files.toList()) Files.copy(file, project.resolve(file.getFileName()));
    }
    var workspace = new Workspace(project);
    var tools = new ArrayList<>(workspace.tools());
    var skills = new Skills(Path.of("lab-22-coding-agent/skills"));
    tools.add(skills.tool());
    var model = new HttpModel(address, name);
    String rules = Files.readString(project.resolve("AGENTS.md"));
    Model spy = (conversation, all) -> {
        if (conversation.size() > 1) print(conversation.getLast());
        var answer = model.answer(conversation, all);
        print(answer);
        return answer;
    };
    var agent = new Agent(spy, Prompt.system(rules, skills), tools,
        call -> !call.arguments().get("file").equals("CartTest.java"),
        () -> { try { String r = workspace.test(); return r.startsWith("PASSED") ? "" : r; }
                catch (Exception e) { return e.toString(); } }, 20);

    long start = System.nanoTime();
    var result = agent.work(Prompt.task("Repair Cart.java so that the tests pass.",
        reason, "run_tests says PASSED.", Instant.now()));
    long seconds = (System.nanoTime() - start) / 1_000_000_000;

    IO.println("\n" + result + ", " + seconds + " seconds");
    IO.println("The tests: " + workspace.test());
    for (var u : model.usage) IO.println("prompt " + u.get("prompt_tokens") + ", from the cache "
        + u.at("/prompt_tokens_details/cached_tokens") + ", answer " + u.get("completion_tokens"));
}

void print(Message m) {
    IO.println("[" + m.role() + "] " + m.text().strip().replace("\n", "\n    "));
    m.calls().forEach(c -> IO.println("    -> " + c.tool() + " " + c.arguments()));
}
