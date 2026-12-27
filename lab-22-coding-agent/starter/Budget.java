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
        // TODO: replace old results of tools with REMOVED until the conversation fits
        return conversation;
    }
}
