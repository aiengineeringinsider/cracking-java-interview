package lab22;

import static org.assertj.core.api.Assertions.*;

import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class AgentTest {
    @TempDir Path temp;
    Path project;
    Workspace workspace;

    @BeforeEach void copyTheProject() throws Exception {
        project = Files.createDirectory(temp.resolve("project"));
        try (var files = Files.list(Path.of("project"))) {
            for (Path file : files.toList()) Files.copy(file, project.resolve(file.getFileName()));
        }
        Files.writeString(temp.resolve("secret.txt"), "password");
        workspace = new Workspace(project);
    }

    Agent agent(Model model, int maxSteps) {
        return new Agent(model, "You are a coding agent.", workspace.tools(), call -> true, () -> "", maxSteps);
    }

    @Test void anAnswerWithoutAToolEndsTheLoop() {
        var result = agent(new ScriptedModel().says("4"), 5).work("What is 2 + 2?");
        assertThat(result).isEqualTo(new Agent.Result("4", 1, true));
    }

    @Test void theResultOfAToolGoesBackToTheModel() {
        var model = new ScriptedModel().wants("read_file", "file", "AGENTS.md").says("done");
        agent(model, 5).work("Read the rules");
        assertThat(model.lastInput()).contains("Money is an int in cents");
        assertThat(model.received.getLast().getLast().callId()).isEqualTo("call-1");
    }

    @Test void theModelGetsTheCompleteConversationEachTime() {
        var model = new ScriptedModel().wants("list_files").wants("read_file", "file", "Cart.java").says("done");
        agent(model, 5).work("Look at the project");
        assertThat(model.received).extracting(List::size).containsExactly(2, 4, 6);
        // The start does not change. A server can use its cache for it.
        assertThat(model.received.get(2).subList(0, 4)).isEqualTo(model.received.get(1));
    }

    @Test void theAgentRepairsARealBug() throws Exception {
        assertThat(workspace.test()).startsWith("FAILED").contains("expected 3000, but was 1000");
        var model = new ScriptedModel()
            .wants("run_tests")
            .wants("read_file", "file", "Cart.java")
            .wants("edit_file", "file", "Cart.java", "old_text", "sum += line.cents();",
                "new_text", "sum += line.cents() * line.quantity();")
            .wants("run_tests")
            .wants("edit_file", "file", "Cart.java", "old_text", "> 5000", "new_text", ">= 5000")
            .wants("run_tests")
            .says("I repaired the quantity and the border value.");
        var result = agent(model, 10).work("Repair the tests");
        assertThat(result.finished()).isTrue();
        assertThat(workspace.test()).startsWith("PASSED");
        assertThat(model.lastInput()).startsWith("PASSED");
    }

    @Test void doneIsNotDoneIfTheCheckFails() {
        var checks = new AtomicInteger();
        var model = new ScriptedModel().says("All tests pass!").says("Now they pass.");
        var agent = new Agent(model, "", workspace.tools(), call -> true,
            () -> checks.incrementAndGet() == 1 ? "FAILED: total" : "", 5);
        assertThat(agent.work("Repair it")).isEqualTo(new Agent.Result("Now they pass.", 2, true));
        assertThat(model.lastInput()).contains("FAILED: total");
    }

    @Test void theLoopHasALimit() {
        var result = agent(new ScriptedModel().wants("list_files"), 7).work("Never stop");
        assertThat(result.finished()).isFalse();
        assertThat(result.steps()).isEqualTo(7);
    }

    @Test void aWrongCallIsATextForTheModelAndNotACrash() {
        var model = new ScriptedModel().wants("delete_all").says("sorry");
        agent(model, 5).work("Clean the folder");
        assertThat(model.lastInput()).startsWith("Error").contains("read_file");

        model = new ScriptedModel().wants("read_file", "file", "Order.java").says("sorry");
        agent(model, 5).work("Read Order.java");
        assertThat(model.lastInput()).startsWith("Error").contains("Order.java");
    }

    @Test void theUserCanSayNo() throws Exception {
        var asked = new ArrayList<String>();
        var model = new ScriptedModel().wants("read_file", "file", "Cart.java")
            .wants("edit_file", "file", "CartTest.java", "old_text", "3000", "new_text", "1000").says("I stop.");
        new Agent(model, "", workspace.tools(), call -> { asked.add(call.tool()); return false; }, () -> "", 5)
            .work("Make the tests green");
        assertThat(asked).containsExactly("edit_file");        // Reading needs no question
        assertThat(model.lastInput()).startsWith("Error");
        assertThat(Files.readString(project.resolve("CartTest.java"))).contains("3000");
    }

    @Test void theProjectHasAWall() throws Exception {
        Files.createSymbolicLink(project.resolve("link.txt"), temp.resolve("secret.txt"));
        for (var name : List.of("../secret.txt", temp.resolve("secret.txt").toString(), "link.txt")) {
            var model = new ScriptedModel().wants("read_file", "file", name).says("done");
            agent(model, 5).work("Read it");
            assertThat(model.lastInput()).as(name).startsWith("Error").doesNotContain("password");
        }
    }

    @Test void aLongResultIsCutInTheMiddle() throws Exception {
        Files.writeString(project.resolve("build.log"), "START" + "x".repeat(100_000) + "REASON");
        var model = new ScriptedModel().wants("read_file", "file", "build.log").says("done");
        agent(model, 5).work("Why does it fail?");
        assertThat(model.lastInput()).startsWith("START").endsWith("REASON").hasSizeLessThan(5_000);
    }

    @Test void onlyTheDescriptionOfASkillIsAlwaysInThePrompt() throws Exception {
        var skills = new Skills(Path.of("skills"));
        String prompt = Prompt.system("- Money is in cents.\n", skills);
        assertThat(prompt).contains("money-tests: How we test prices", "release: How we build")
            .doesNotContain("tolerance", "change log");

        var model = new ScriptedModel().wants("skill", "name", "money-tests").says("done");
        new Agent(model, prompt, List.of(skills.tool()), call -> true, () -> "", 5).work("Test the total");
        assertThat(model.lastInput()).contains("tolerance").doesNotContain("change log");
    }

    @Test void theSystemPromptDoesNotChangeWithTheTime() throws Exception {
        var skills = new Skills(Path.of("skills"));
        assertThat(Prompt.system("rules", skills)).isEqualTo(Prompt.system("rules", skills));
        String task = Prompt.task("repair the total", "customers pay too little", "run_tests passes",
            Instant.parse("2027-01-04T09:00:00Z"));
        assertThat(task.lines()).hasSize(4);
        assertThat(task).endsWith("(Time: 2027-01-04T09:00:00Z)");
    }

    @Test void oldResultsLeaveTheConversationFirst() {
        var call = new Message.Call("call-1", "read_file", Map.of());
        var long1 = Message.result(call, "a".repeat(4_000));
        var long2 = Message.result(call, "b".repeat(4_000));
        var conversation = List.of(Message.system("s"), Message.user("the task"), long1, long2,
            Message.assistant("I see the reason"));
        var shorter = Budget.fit(conversation, 1_500, 2);
        assertThat(Budget.tokens(shorter)).isLessThanOrEqualTo(1_500);
        assertThat(shorter.get(1).text()).isEqualTo("the task");
        assertThat(shorter.get(2).text()).isEqualTo(Budget.REMOVED);
        assertThat(shorter.get(3)).isEqualTo(long2);
        assertThat(Budget.fit(conversation, 100_000, 2)).isEqualTo(conversation);
    }
}
