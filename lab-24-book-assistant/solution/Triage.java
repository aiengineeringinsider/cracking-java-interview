package lab24;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/** Turns the email of a customer into a value that Java can use. */
@Service
public class Triage {
    public enum Kind { RETURN, DELIVERY, PAYMENT, OTHER }

    public record Ticket(Kind kind,
        @Nullable @JsonPropertyDescription("Number of the order, or null") String order,
        @JsonPropertyDescription("The problem in at most ten words") String summary) {}

    private final ChatClient client;

    public Triage(ChatClient.Builder builder) {
        client = builder.clone()
            .defaultSystem("You sort the mail of a bookstore. Copy numbers exactly.").build();
    }

    public Ticket read(String mail) {
        Ticket ticket;
        try {
            ticket = client.prompt()
                .user(user -> user.text("The mail:\n{mail}").param("mail", mail))
                .call().entity(Ticket.class, spec -> spec.validateSchema());
        } catch (RuntimeException e) {
            return new Ticket(Kind.OTHER, null, "A person has to read it");
        }
        boolean invented = ticket.order() != null && !mail.contains(ticket.order());
        return invented ? new Ticket(ticket.kind(), null, ticket.summary()) : ticket;
    }
}
