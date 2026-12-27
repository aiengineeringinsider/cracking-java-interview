package lab24;

import java.util.stream.Collectors;
import org.springframework.ai.mcp.annotation.McpTool;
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
    @McpTool(name = "search_policies", description = ABOUT)
    public String searchPolicies(
            @McpToolParam(description = "The question in one sentence") String question) {
        var found = policies.forCustomers(question);
        if (found.isEmpty()) return NOTHING;
        return found.stream()
            .map(part -> "[" + part.getMetadata().get("policy") + "] " + part.getText())
            .collect(Collectors.joining("\n\n"));
    }
}
