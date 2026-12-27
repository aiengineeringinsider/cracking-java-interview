package lab24;

import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {
    private final Orders orders;

    OrderTools(Orders orders) { this.orders = orders; }

    // TODO step 1: who the customer is comes from the login (ToolContext), never from the model
    @Tool(description = "Lists the orders of a customer: number, book, status")
    List<Orders.Order> myOrders(String customer) { return orders.of(customer); }

    // TODO step 2: a person has to confirm this
    @Tool(description = "Cancels one order that is not shipped yet")
    String cancelOrder(@ToolParam(description = "Number of the order, such as 1001")
            String number, String customer) {
        return orders.cancel(number, customer) ? "Order " + number + " is cancelled."
            : "Nothing changed. The customer has no new order with the number " + number + ".";
    }
}
