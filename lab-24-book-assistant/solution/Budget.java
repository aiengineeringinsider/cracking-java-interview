package lab24;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Counts the tokens of each customer and day, and stops at the limit. */
@Component
public class Budget implements CallAdvisor {
    public static class Exceeded extends RuntimeException {}

    private final JdbcClient db;
    private final long limit;

    Budget(JdbcClient db, @Value("${shop.tokens-per-day}") long limit) {
        this.db = db;
        this.limit = limit;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        var customer = (String) request.context().get("customer");
        if (used(customer) >= limit) throw new Exceeded();
        var response = chain.nextCall(request);
        var usage = response.chatResponse().getMetadata().getUsage();
        db.sql("""
            insert into token_use values (?, current_date, ?)
            on conflict (customer, day)
            do update set tokens = token_use.tokens + excluded.tokens""")
            .params(customer, usage.getTotalTokens()).update();
        return response;
    }

    public long used(String customer) {
        return db.sql("select tokens from token_use where customer = ? and day = current_date")
            .param(customer).query(Long.class).optional().orElse(0L);
    }

    /** Behind the tool loop and the session, so it sees every call to the model. */
    @Override public int getOrder() { return HIGHEST_PRECEDENCE + 2000; }

    @Override public String getName() { return "budget"; }
}
