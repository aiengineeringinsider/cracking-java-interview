// java @target/lab-24 examples/ch24/Rounds.java
import org.springframework.ai.chat.client.*;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.chat.model.*;
import org.springframework.ai.chat.prompt.*;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.core.Ordered;
import reactor.core.publisher.Flux;

/** Counts how often it is called. The order decides if it is outside or inside the tool loop. */
static class Counter implements CallAdvisor {
    final int order;
    int calls;

    Counter(int order) { this.order = order; }

    @Override public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        calls++;
        return chain.nextCall(request);
    }

    @Override public int getOrder() { return order; }

    @Override public String getName() { return "counter " + order; }
}

static class Clock { @Tool(description = "The time") String time() { return "10:15"; } }

/** Asks for the time twice, and then answers. */
static class Model implements ChatModel {
    int calls;

    @Override public ChatResponse call(Prompt prompt) {
        var wants = List.of(new AssistantMessage.ToolCall("c" + calls, "function", "time", "{}"));
        var answer = ++calls < 3 ? AssistantMessage.builder().content("").toolCalls(wants).build()
            : new AssistantMessage("It is late.");
        return new ChatResponse(List.of(new Generation(answer)));
    }

    @Override public Flux<ChatResponse> stream(Prompt prompt) { return Flux.just(call(prompt)); }

    @Override public ChatOptions getOptions() { return ToolCallingChatOptions.builder().build(); }
}

void main() {
    // part: two places for the same advisor
    var outside = new Counter(Ordered.HIGHEST_PRECEDENCE);
    var inside = new Counter(Ordered.HIGHEST_PRECEDENCE + 2000);
    var client = ChatClient.builder(new Model())
        .defaultAdvisors(outside, inside).defaultTools(new Clock()).build();

    IO.println(client.prompt("What time is it?").call().content());  // => It is late.
    IO.println("Outside the loop: " + outside.calls);                // => Outside the loop: 1
    IO.println("Inside the loop: " + inside.calls);                  // => Inside the loop: 3

    client.prompt("And now?").stream().content().blockLast();
    IO.println("After stream(): " + inside.calls);                   // => After stream(): 3
    // end
}
