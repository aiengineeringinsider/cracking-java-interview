// java @target/lab-22 examples/ch22/OneStep.java
import lab22.*;

/** One round of the loop, with a model that has a fixed answer. */
void main() {
    var stock = new Tool("stock", "Copies of a book in stock.", List.of("isbn"), false,
        a -> a.get("isbn").equals("9780441172719") ? "3" : "0");
    Model model = (conversation, tools) -> conversation.getLast().role().equals("tool")
        ? Message.assistant("We have " + conversation.getLast().text() + " copies.")
        : Message.assistant("", new Message.Call("1", "stock", Map.of("isbn", "9780441172719")));
    var agent = new Agent(model, "You answer questions about books.", List.of(stock), c -> true, () -> "", 5);
    IO.println(agent.work("How many copies of 9780441172719?").text());  // => We have 3 copies.
    for (var m : agent.conversation()) IO.println(m.role());
    // => system
    // => user
    // => assistant
    // => tool
    // => assistant
}
