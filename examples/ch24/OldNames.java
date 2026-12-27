// java @target/lab-24 examples/ch24/OldNames.java
/** Names from old tutorials, and what Spring AI 2.1 says about them. */
void main() {
    for (var name : List.of("chat.memory.ChatMemory", "chat.memory.MessageWindowChatMemory",
            "chat.client.advisor.MessageChatMemoryAdvisor", "chat.client.advisor.PromptChatMemoryAdvisor",
            "model.function.FunctionCallback", "chat.client.advisor.ToolCallAdvisor",
            "chat.client.advisor.vectorstore.QuestionAnswerAdvisor", "session.SessionService", "tool.annotation.Tool"))
        IO.println(name.substring(name.lastIndexOf('.') + 1) + ": " + state("org.springframework.ai." + name));
    // => ChatMemory: will be removed
    // => MessageWindowChatMemory: will be removed
    // => MessageChatMemoryAdvisor: will be removed
    // => PromptChatMemoryAdvisor: gone
    // => FunctionCallback: gone
    // => ToolCallAdvisor: will be removed
    // => QuestionAnswerAdvisor: fine
    // => SessionService: fine
    // => Tool: fine
}

String state(String name) {
    try {
        var old = Class.forName(name).getAnnotation(Deprecated.class);
        return old == null ? "fine" : old.forRemoval() ? "will be removed" : "deprecated";
    } catch (ClassNotFoundException e) { return "gone"; }
}
