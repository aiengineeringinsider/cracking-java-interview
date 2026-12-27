package lab22;

import java.util.List;
import java.util.Map;

/** The model reads the name, the description, and the parameters. It never sees the code. */
public record Tool(String name, String description, List<String> parameters, boolean changesFiles, Action action) {

    public interface Action {
        String run(Map<String, String> arguments) throws Exception;
    }
}
