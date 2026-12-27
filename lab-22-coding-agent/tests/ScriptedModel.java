package lab22;

import java.util.*;

/** A model for tests: it gives the answers that we wrote, and it keeps what it received. */
class ScriptedModel implements Model {
    final Deque<Message> answers = new ArrayDeque<>();
    final List<List<Message>> received = new ArrayList<>();
    private int calls;

    ScriptedModel wants(String tool, String... pairs) {
        var arguments = new LinkedHashMap<String, String>();
        for (int i = 0; i < pairs.length; i += 2) arguments.put(pairs[i], pairs[i + 1]);
        answers.add(Message.assistant("", new Message.Call("call-" + ++calls, tool, arguments)));
        return this;
    }

    ScriptedModel says(String text) { answers.add(Message.assistant(text)); return this; }

    @Override public Message answer(List<Message> conversation, Collection<Tool> tools) {
        received.add(conversation);
        return answers.size() > 1 ? answers.poll() : answers.peek();       // The last answer comes again
    }

    /** The last text that the model received. */
    String lastInput() { return received.getLast().getLast().text(); }
}
