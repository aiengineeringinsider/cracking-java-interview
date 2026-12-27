package lab22;

import java.util.List;
import java.util.Map;

/** One entry of the conversation. The model has no memory, so it gets the complete list each time. */
public record Message(String role, String text, List<Call> calls, String callId) {

    /** The model wants this tool with these arguments. It is only text until the agent acts. */
    public record Call(String id, String tool, Map<String, String> arguments) {}

    public static Message system(String text) { return new Message("system", text, List.of(), null); }

    public static Message user(String text) { return new Message("user", text, List.of(), null); }

    public static Message assistant(String text, Call... calls) {
        return new Message("assistant", text, List.of(calls), null);
    }

    public static Message result(Call call, String text) {
        return new Message("tool", text, List.of(), call.id());
    }
}
