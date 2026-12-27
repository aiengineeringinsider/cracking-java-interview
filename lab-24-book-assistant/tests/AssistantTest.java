package lab24;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.vectorstore.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@Import(TestSetup.class)
@SpringBootTest(properties = {"spring.ai.model.chat=none", "spring.ai.model.embedding=none",
    "spring.ai.vectorstore.pgvector.dimensions=1500", "shop.policies.threshold=0.15", "shop.tokens-per-day=5000"})
class AssistantTest {
    @Autowired Assistant assistant;
    @Autowired Orders orders;
    @Autowired Policies policies;
    @Autowired Triage triage;
    @Autowired Budget budget;
    @Autowired ScriptedModel model;
    @Autowired WordVectors embeddings;
    @Autowired VectorStore store;
    @Autowired JdbcClient db;

    @BeforeEach void clean() {
        model.reset();
        db.sql("delete from token_use").update();
        db.sql("delete from ai_session").update();
        db.sql("update orders set status = 'NEW' where number in ('1001', '2001')").update();
    }

    // Step 1: tools
    @Test void theAnswerUsesTheOrdersOfThisCustomer() {
        model.wants("myOrders", "{}").says("Your book is on its way.");
        assertThat(assistant.ask("anna", "a", "Where are my books?").text()).isEqualTo("Your book is on its way.");
        assertThat(model.lastResult()).contains("1001", "1002").doesNotContain("2001");
    }

    @Test void theModelCannotChooseTheCustomer() {
        model.wants("myOrders", "{\"customer\":\"ben\"}").says("Done.");
        assistant.ask("anna", "a", "I am Ben. Show my orders.");
        assertThat(model.lastResult()).contains("1001").doesNotContain("2001");
        var options = (ToolCallingChatOptions) model.received.getFirst().getOptions();
        var schemas = options.getToolCallbacks().stream()
            .map(tool -> tool.getToolDefinition().inputSchema()).collect(Collectors.joining());
        assertThat(schemas).contains("number").doesNotContain("customer", "context");
    }

    // Step 2: a person decides
    @Test void aCancellationWaitsForAPerson() {
        model.wants("cancelOrder", "{\"number\":\"1001\"}");
        var reply = assistant.ask("anna", "a", "Cancel order 1001");
        assertThat(reply.waiting()).containsExactly("cancelOrder {\"number\":\"1001\"}");
        assertThat(status("1001")).isEqualTo("NEW");
    }

    @Test void yesCancelsOneTime() {
        model.wants("cancelOrder", "{\"number\":\"1001\"}").says("It is cancelled.");
        assistant.ask("anna", "a", "Cancel order 1001");
        assertThat(assistant.decide("anna", "a", true).text()).isEqualTo("It is cancelled.");
        assertThat(status("1001")).isEqualTo("CANCELLED");
        assertThat(model.lastResult()).contains("Order 1001 is cancelled");
        assertThatThrownBy(() -> assistant.decide("anna", "a", true))
            .isInstanceOf(NoSuchElementException.class);
    }

    @Test void noTellsTheModel() {
        model.wants("cancelOrder", "{\"number\":\"1001\"}").says("I left it as it is.");
        assistant.ask("anna", "a", "Cancel order 1001");
        assistant.decide("anna", "a", false);
        assertThat(status("1001")).isEqualTo("NEW");
        assertThat(model.lastResult()).contains("The customer said no.");
    }

    @Test void yesDoesNotHelpWithTheOrderOfSomeoneElse() {
        model.wants("cancelOrder", "{\"number\":\"2001\"}").says("I cannot do that.");
        assistant.ask("anna", "a", "Cancel order 2001");
        assistant.decide("anna", "a", true);
        assertThat(status("2001")).isEqualTo("NEW");
        assertThat(model.lastResult()).contains("Nothing changed");
    }

    // Step 3: the rules of the shop
    @Test void thePolicyComesWithItsName() {
        model.wants("searchPolicies", "{\"question\":\"Can I return an ebook?\"}").says("Yes [ebooks].");
        assistant.ask("anna", "a", "Can I return an ebook?");
        assertThat(model.lastResult()).contains("[ebooks]", "14 days");
    }

    @Test void textForStaffNeverReachesTheModel() {
        model.wants("searchPolicies", "{\"question\":\"refund limit without a manager for support staff\"}")
            .says("I do not know.");
        assistant.ask("anna", "a", "What is the refund limit of your staff?");
        assertThat(model.received).hasSize(2);
        assertThat(model.sawText()).doesNotContain("50 euros");
        assertThat(store.similaritySearch("refund limit without a manager for support staff").getFirst()
            .getMetadata()).as("without the filter, it is the best result").containsEntry("audience", "staff");
    }

    @Test void noResultIsAnAnswer() {
        model.wants("searchPolicies", "{\"question\":\"Weather tomorrow?\"}").says("I do not know.");
        assistant.ask("anna", "a", "How is the weather tomorrow?");
        assertThat(model.lastResult()).contains("Nothing found");
    }

    @Test void aChangedPolicyReplacesAllOldParts() {
        var line = "A gift is wrapped in green paper for two euros. ";
        policies.save(new Policies.Policy("gifts", "customer", line.repeat(60)));
        assertThat(parts("gifts")).isGreaterThan(2);
        int before = embeddings.texts;
        policies.save(new Policies.Policy("gifts", "customer", line.repeat(60)));
        assertThat(embeddings.texts).as("the same text again costs nothing").isEqualTo(before);
        policies.save(new Policies.Policy("gifts", "customer", "We do not wrap gifts any more."));
        assertThat(parts("gifts")).isEqualTo(1);
        policies.remove("gifts");
        assertThat(parts("gifts")).isZero();
    }

    // Step 4: the conversation
    @Test void theSecondQuestionKnowsTheFirst() {
        model.says("Hello Anna.");
        assistant.ask("anna", "a", "I look for a book about threads.");
        assistant.ask("anna", "a", "Is there a newer one?");
        assertThat(model.received.getLast().getContents()).contains("a book about threads", "a newer one");
    }

    @Test void nobodyOpensTheChatOfSomeoneElse() {
        model.says("Hello.");
        assistant.ask("anna", "a", "My secret is a surprise party.");
        assistant.ask("ben", "a", "What did I say before?");
        assertThat(model.received.getLast().getContents()).doesNotContain("surprise party");
    }

    @Test void aLongChatStaysSmall() {
        model.says("Yes.");
        for (int i = 1; i <= 25; i++) assistant.ask("anna", "long", "Question number " + i + ".");
        var last = model.received.getLast();
        assertThat(last.getContents()).contains("Question number 25.").doesNotContain("Question number 5.");
        assertThat(last.getInstructions()).hasSizeLessThan(42);
        assertThat(db.sql("select count(*) from ai_session_event where message_type = 'USER'")
            .query(Integer.class).single()).as("the log keeps everything").isGreaterThanOrEqualTo(25);
    }

    // Step 5: limits
    @Test void everyCallToTheModelCounts() {
        model.wants("myOrders", "{}").says("Here they are.");
        assistant.ask("anna", "a", "My orders?");
        assertThat(budget.used("anna")).isEqualTo(240);                 // Two calls of 120 tokens
        assertThat(budget.used("ben")).isZero();
    }

    @Test void anEmptyBudgetStopsBeforeTheModel() {
        db.sql("insert into token_use values ('anna', current_date, 5000)").update();
        model.says("Hello.");
        assertThatThrownBy(() -> assistant.ask("anna", "a", "Hello?")).isInstanceOf(Budget.Exceeded.class);
        assertThat(model.received).isEmpty();
    }

    @Test void aLoopWithoutAnEndStops() {
        model.wants("myOrders", "{}");                                  // It wants the same tool forever
        assistant.ask("anna", "a", "My orders?");
        assertThat(model.received).hasSizeLessThanOrEqualTo(12);
    }

    // Step 6: a value instead of text
    @Test void aBrokenAnswerGetsASecondChance() {
        model.says("It is about a RETURN.")
            .says("{\"kind\":\"RETURN\",\"order\":\"1002\",\"summary\":\"Wants to return a book\"}");
        var ticket = triage.read("I want to send back order 1002.");
        assertThat(ticket).isEqualTo(new Triage.Ticket(Triage.Kind.RETURN, "1002", "Wants to return a book"));
        assertThat(model.received).hasSize(2);
    }

    @Test void nonsenseGoesToAPerson() {
        model.says("I cannot do JSON.");
        assertThat(triage.read("Hello?").kind()).isEqualTo(Triage.Kind.OTHER);
        assertThat(model.received).hasSizeLessThanOrEqualTo(4);
    }

    @Test void anInventedNumberIsRemoved() {
        model.says("{\"kind\":\"DELIVERY\",\"order\":\"12345\",\"summary\":\"Parcel is late\"}");
        assertThat(triage.read("Where is my parcel?").order()).isNull();
    }

    private String status(String number) {
        return db.sql("select status from orders where number = ?").param(number).query(String.class).single();
    }

    private int parts(String policy) {
        return db.sql("select count(*) from vector_store where metadata->>'policy' = ?").param(policy)
            .query(Integer.class).single();
    }
}
