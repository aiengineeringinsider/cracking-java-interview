package lab22;

import java.util.*;

/** Makes room in a long conversation. */
public class Budget {
    static final String REMOVED = "[old result removed. Run the tool again if you need it]";

    /** A rough rule for English and code. Use the number in the answer of the server for real decisions. */
    public static int tokens(List<Message> conversation) {
        return conversation.stream().mapToInt(m -> m.text().length()
            + m.calls().stream().mapToInt(c -> c.arguments().toString().length()).sum()).sum() / 4;
    }

    /** Removes results of tools, the oldest first, until the rest fits. The last ones stay. */
    public static List<Message> fit(List<Message> conversation, int maxTokens, int keepLast) {
        var result = new ArrayList<>(conversation);
        for (int i = 0; i < result.size() - keepLast && tokens(result) > maxTokens; i++) {
            Message m = result.get(i);
            if (m.role().equals("tool") && m.text().length() > REMOVED.length())
                result.set(i, new Message(m.role(), REMOVED, m.calls(), m.callId()));
        }
        return result;
    }
}
