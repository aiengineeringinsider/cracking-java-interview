// java @target/lab-22 model-runs/SkillHelps.java [address] [model]
import java.nio.file.*;
import lab22.*;

/** Does the skill "spring-boot-42" change what the model writes? We look for each import in the libraries. */
void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:12434/engines/v1";
    String name = args.length > 1 ? args[1] : "ai/qwen3.5:4b-q4_K_M";
    String skill = Files.readString(Path.of("agent-kit/claude/skills/spring-boot-42/SKILL.md"));
    var questions = Map.of(
        "Replace the bean PriceClient with a Mockito mock in a @SpringBootTest.", "MockitoBean",
        "Read a JSON text into a record with Jackson.", "tools.jackson",
        "Which starter do I need in the pom.xml to use RabbitMQ?", "spring-boot-starter-rabbitmq",
        "Start a PostgreSQL container in a test with Testcontainers. Show the import.",
        "org.testcontainers.postgresql.PostgreSQLContainer");
    var model = new HttpModel(address, name);
    for (boolean withSkill : List.of(false, true)) {
        int correct = 0;
        for (var q : new TreeMap<>(questions).entrySet()) {
            String system = "The project uses Spring Boot 4.2 and Java 25. Answer with less than ten lines of code."
                + (withSkill ? "\n\n" + skill : "");
            String text = model.answer(List.of(Message.system(system), Message.user(q.getKey())), List.of()).text();
            boolean good = text.contains(q.getValue());
            if (good) correct++;
            IO.println("--- skill " + withSkill + ", " + (good ? "correct" : "wrong") + ": " + q.getKey());
            text.lines().filter(l -> l.contains("import ") || l.contains("@Mock") || l.contains("artifactId"))
                .forEach(IO::println);
        }
        IO.println("=== with the skill: " + withSkill + ", correct: " + correct + " of " + questions.size());
    }
}
