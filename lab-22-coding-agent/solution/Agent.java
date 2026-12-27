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
        for (int step = 1; step <= maxSteps; step++) {
            Message answer = model.answer(List.copyOf(conversation), tools.values());
            conversation.add(answer);
            for (var call : answer.calls())
                conversation.add(Message.result(call, use(call)));
            if (!answer.calls().isEmpty()) continue;           // The model must see the results

            String problem = check.get();                      // It says "done". Is it?
            if (problem.isEmpty()) return new Result(answer.text(), step, true);
            conversation.add(Message.user("The check fails:\n" + shorten(problem)));
        }
        return new Result("Stopped after " + maxSteps + " steps", maxSteps, false);
    }

    /** Each problem becomes a text for the model. An exception here would end the work. */
    private String use(Message.Call call) {
        Tool tool = tools.get(call.tool());
        if (tool == null) return "Error: use one of these tools: " + tools.keySet();
        if (tool.changesFiles() && !permission.test(call))
            return "Error: the user does not allow this. Do not try it again.";
        try {
            return shorten(tool.action().run(call.arguments()));
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    /** Keeps the start and the end. In a log of Maven, the reason is often at the end. */
    static String shorten(String text) {
        if (text.length() <= MAX_RESULT) return text;
        int half = MAX_RESULT / 2;
        return text.substring(0, half) + "\n[" + (text.length() - MAX_RESULT) + " characters removed]\n"
            + text.substring(text.length() - half);
    }

    public List<Message> conversation() { return List.copyOf(conversation); }
}
