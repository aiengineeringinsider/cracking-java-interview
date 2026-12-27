package lab24;

import java.util.*;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.chat.metadata.*;
import org.springframework.ai.chat.model.*;
import org.springframework.ai.chat.prompt.*;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

/** A model for tests: it gives the answers that we wrote, and it keeps what it received. */
class ScriptedModel implements ChatModel {
    final Deque<AssistantMessage> answers = new ArrayDeque<>();
    final List<Prompt> received = new ArrayList<>();
    private int calls;

    ScriptedModel wants(String tool, String arguments) {
        var call = new AssistantMessage.ToolCall("call-" + ++calls, "function", tool, arguments);
        answers.add(AssistantMessage.builder().content("").toolCalls(List.of(call)).build());
        return this;
    }

    ScriptedModel says(String text) { answers.add(new AssistantMessage(text)); return this; }

    @Override public ChatResponse call(Prompt prompt) {
        received.add(prompt);
        var answer = answers.size() > 1 ? answers.poll() : answers.peek();        // The last one comes again
        return new ChatResponse(List.of(new Generation(answer)),
            ChatResponseMetadata.builder().usage(new DefaultUsage(100, 20)).build());
    }

    /** Without this type, the ChatClient sends no tools and runs none. */
    @Override public ChatOptions getOptions() { return ToolCallingChatOptions.builder().build(); }

    void reset() { answers.clear(); received.clear(); }

    /** Everything that the model could read in all its calls. */
    String sawText() {
        var text = new StringBuilder();
        for (var prompt : received) for (var message : prompt.getInstructions()) {
            text.append(message.getText()).append('\n');
            if (message instanceof ToolResponseMessage results)
                results.getResponses().forEach(result -> text.append(result.responseData()).append('\n'));
        }
        return text.toString();
    }

    /** The results of the tools in the last call. */
    String lastResult() {
        var last = received.getLast().getInstructions().getLast();
        return ((ToolResponseMessage) last).getResponses().getFirst().responseData();
    }
}
