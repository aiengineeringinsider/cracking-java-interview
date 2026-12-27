package lab23;

import static org.assertj.core.api.Assertions.*;

import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AgentReadyTest {
    @TempDir Path project;

    @BeforeEach void aProject() throws Exception {
        Files.createDirectories(project.resolve("db/migration"));
        Files.writeString(project.resolve("db/migration/V1__books.sql"), "create table books (id int);");
    }

    String call(String tool, String field, String value) {
        return "{\"session_id\":\"abc\",\"tool_name\":\"" + tool + "\",\"tool_input\":{\"" + field + "\":\"" + value
            + "\",\"content\":\"text\"}}";
    }

    boolean stopped(String json) { return Guard.reasonToStop(json, project).isPresent(); }

    @Test void anOldMigrationStaysAsItIs() {
        assertThat(stopped(call("Edit", "file_path", "db/migration/V1__books.sql"))).isTrue();
        assertThat(stopped(call("Write", "file_path", project + "/db/migration/V1__books.sql"))).isTrue();
        assertThat(stopped(call("Edit", "file_path", "db/../db/migration/V1__books.sql"))).isTrue();
        assertThat(Guard.reasonToStop(call("Edit", "file_path", "db/migration/V1__books.sql"), project).get())
            .contains("Write a new migration");                             // The model learns what to do
    }

    @Test void newMigrationsAndCodeAreFree() {
        assertThat(stopped(call("Write", "file_path", "db/migration/V2__price.sql"))).isFalse();
        assertThat(stopped(call("Edit", "file_path", "src/main/java/Books.java"))).isFalse();
        assertThat(stopped(call("Read", "file_path", "db/migration/V1__books.sql"))).isFalse();
    }

    @ParameterizedTest @ValueSource(strings = {".env", "config/.env.production"})
    void secretsAreClosed(String file) {
        assertThat(stopped(call("Write", "file_path", file))).isTrue();
    }

    @ParameterizedTest @ValueSource(strings = {"mvn package -DskipTests", "git push --force origin main",
        "git push origin main -f", "mvn -Dmaven.test.skip=true install"})
    void shortcutsAreClosed(String command) {
        assertThat(stopped(call("Bash", "command", command))).isTrue();
    }

    @ParameterizedTest @ValueSource(strings = {"mvn -q test", "git push origin feature/total", "git status"})
    void normalCommandsAreFree(String command) {
        assertThat(stopped(call("Bash", "command", command))).isFalse();
    }

    @Test void inDoubtTheGuardStops() {
        assertThat(stopped("this is not JSON")).isTrue();
        assertThat(stopped("{\"tool_name\":\"Edit\",\"tool_input\":{}}")).isTrue();
        // The content of a file cannot pretend to be the path
        assertThat(stopped("{\"tool_name\":\"Write\",\"tool_input\":{\"content\":\"{\\\"file_path\\\":\\\"A.java\\\"}\","
            + "\"file_path\":\"db/migration/V1__books.sql\"}}")).isTrue();
    }

    @Test void theExitCodeStopsTheAgent() throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        for (var file : List.of("db/migration/V1__books.sql", "Books.java")) {
            var process = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), "lab23.Guard")
                .directory(project.toFile()).start();
            try (var in = process.getOutputStream()) { in.write(call("Edit", "file_path", file).getBytes()); }
            assertThat(process.waitFor(20, TimeUnit.SECONDS)).isTrue();
            assertThat(process.exitValue()).as(file).isEqualTo(file.endsWith(".sql") ? 2 : 0);
        }
    }

    @Test void theReportHasOnlyWhatTheModelNeeds() throws Exception {
        String report = TestReport.of(Path.of("reports"));
        assertThat(report).startsWith("5 tests, 2 failed\n")
            .contains("CartTest.total (CartTest.java:14)", "expected: <3000> but was: <1000>")
            .contains("StockTest.lastCopy", "Connection refused")
            .doesNotContain("org.junit", "at java.base");
        assertThat(report.length()).isLessThan(500);
        assertThatThrownBy(() -> TestReport.of(project)).hasMessageContaining("No test ran");
    }

    @Test void manyFailuresGiveAShortReport() throws Exception {
        Files.writeString(project.resolve("TEST-shop.AllTest.xml"), "<testsuite>"
            + "<testcase name='a' classname='shop.AllTest'><failure message='no name'>x</failure></testcase>".repeat(44)
            + "</testsuite>");
        assertThat(TestReport.of(project)).startsWith("44 tests, 44 failed\n").endsWith("... and 34 more\n")
            .hasLineCount(22);
    }

    @Test void aSkillHasRulesToo() throws Exception {
        Path skill = Files.createDirectory(project.resolve("slow-query"));
        Files.writeString(skill.resolve("SKILL.md"), """
            ---
            name: slow-query
            description: How we find the reason for a slow query. Use it when a query needs more than 100 ms.
            ---
            Read [the plan](references/plan.md) first.
            """);
        assertThat(SkillCheck.problems(skill)).containsExactly("slow-query: references/plan.md does not exist");
        Files.createDirectory(skill.resolve("references"));
        Files.writeString(skill.resolve("references/plan.md"), "explain (analyze, buffers) ...");
        assertThat(SkillCheck.problems(skill)).isEmpty();

        Files.writeString(skill.resolve("SKILL.md"), "---\nname: Slow_Query\ndescription: Queries.\n---\n" + "x\n".repeat(501));
        assertThat(SkillCheck.problems(skill)).hasSize(4);
        Files.writeString(skill.resolve("SKILL.md"), "Just text");
        assertThat(SkillCheck.problems(skill)).hasSize(1);
    }

    @Test void theSkillsOfTheKitAreCorrect() throws Exception {
        try (var skills = Files.list(Path.of("../agent-kit/claude/skills"))) {
            for (Path skill : skills.toList()) assertThat(SkillCheck.problems(skill)).isEmpty();
        }
    }

    @Test void theRulesForTheAgentAreShort() throws Exception {
        var rules = Files.readAllLines(Path.of("../agent-kit/AGENTS.md"));
        assertThat(rules.size()).isBetween(5, 60);
        assertThat(rules).anyMatch(l -> l.contains("mvn -q test"));       // How does it check its work?
        assertThat(Files.readString(Path.of("../agent-kit/CLAUDE.md"))).startsWith("@AGENTS.md");
    }

    @Test void theHooksOfTheKitAreTheseClasses() throws Exception {
        for (var name : List.of("Guard.java", "TestReport.java")) {
            String hook = Files.readString(Path.of("../agent-kit/claude/hooks", name));
            assertThat(hook).startsWith("import ");
            var process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "../agent-kit/claude/hooks/" + name, "reports").start();
            try (var in = process.getOutputStream()) { in.write(call("Bash", "command", "git push -f").getBytes()); }
            assertThat(new String(process.getErrorStream().readAllBytes())).containsAnyOf("not allowed", "2 failed");
            assertThat(process.waitFor()).isEqualTo(2);
        }
    }
}
