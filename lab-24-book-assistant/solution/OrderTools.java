package lab24;

import java.util.List;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {
    private final Orders orders;

    OrderTools(Orders orders) { this.orders = orders; }

    @Tool(description = "Lists the orders of the customer who is asking: number, book, status")
    List<Orders.Order> myOrders(ToolContext context) { return orders.of(customer(context)); }

    @Tool(description = "Cancels one order that is not shipped yet", requiresConfirmation = true)
    String cancelOrder(@ToolParam(description = "Number of the order, such as 1001")
            String number, ToolContext context) {
        return orders.cancel(number, customer(context)) ? "Order " + number + " is cancelled."
            : "Nothing changed. The customer has no new order with the number " + number + ".";
    }

    /** The login decides who the customer is. The model cannot see or change this value. */
    private static String customer(ToolContext context) {
        return (String) context.getContext().get("customer");
    }
}
