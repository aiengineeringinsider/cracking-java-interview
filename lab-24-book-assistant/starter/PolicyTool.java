package lab24;

import java.util.stream.Collectors;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/** One search, for our assistant (@Tool) and for agents of others (@McpTool). */
@Component
public class PolicyTool {
    static final String ABOUT = "Searches the rules of the shop, such as returns or delivery";
    static final String NOTHING = "Nothing found. Say that you do not know. Offer a colleague.";

    private final Policies policies;

    PolicyTool(Policies policies) { this.policies = policies; }

    @Tool(description = ABOUT)
    // TODO step 7: @McpTool, so that agents of others can search too
    public String searchPolicies(
            @McpToolParam(description = "The question in one sentence") String question) {
        var found = policies.forCustomers(question);
        // TODO step 3: name the policy, and say it clearly if there is no result
        return found.stream().map(part -> part.getText())
            .collect(Collectors.joining("\n\n"));
    }
}
