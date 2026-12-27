package lab22;

import java.util.*;
import java.util.function.*;

public class Agent {
    static final int MAX_RESULT = 4_000;                       // Characters, approximately 1,000 tokens

    public record Result(String text, int steps, boolean finished) {}

    private final Model model;
    private final Map<String, Tool> tools = new LinkedHashMap<>();
    private final Predicate<Message.Call> permission;          // Asks a person, or reads a list of rules
    private final Supplier<String> check;                      // Empty if the work is correct
    private final int maxSteps;
    private final List<Message> conversation = new ArrayList<>();

    public Agent(Model model, String systemPrompt, List<Tool> tools,
                 Predicate<Message.Call> permission, Supplier<String> check, int maxSteps) {
        this.model = model;
        this.permission = permission;
        this.check = check;
        this.maxSteps = maxSteps;
        tools.forEach(tool -> this.tools.put(tool.name(), tool));
        conversation.add(Message.system(systemPrompt));
    }

    /** The loop: ask the model, use the tools that it wants, and send the results back. */
    public Result work(String task) {
        conversation.add(Message.user(task));
        // TODO: ask the model, use the tools that it wants, and send the results back.
        // TODO: stop when the model wants no tool and the check is empty, or after maxSteps.
        Message answer = model.answer(List.copyOf(conversation), tools.values());
        conversation.add(answer);
        return new Result(answer.text(), 1, true);
    }

    /** Each problem becomes a text for the model. An exception here would end the work. */
    private String use(Message.Call call) {
        // TODO: an unknown tool, a forbidden tool, and an exception give a text that starts with "Error"
        throw new UnsupportedOperationException("TODO: use");
    }

    /** Keeps the start and the end. In a log of Maven, the reason is often at the end. */
    static String shorten(String text) {
        return text;                                           // TODO: cut the middle
    }

    public List<Message> conversation() { return List.copyOf(conversation); }
}
