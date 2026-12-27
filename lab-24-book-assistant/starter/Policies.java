package lab24;

import java.util.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.*;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** The rules of the shop as text with numbers for their meaning. */
@Service
public class Policies {
    /** The audience is "customer" or "staff". */
    public record Policy(String name, String audience, String text) {}

    private final VectorStore store;
    private final EmbeddingModel embeddings;
    private final TransactionTemplate transaction;
    private final JdbcClient db;
    private final double threshold;
    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
        .withChunkSize(200).withChunkOverlap(30).build();

    Policies(VectorStore store, EmbeddingModel embeddings, TransactionTemplate transaction,
            JdbcClient db, @Value("${shop.policies.threshold}") double threshold) {
        this.store = store;
        this.embeddings = embeddings;
        this.transaction = transaction;
        this.db = db;
        this.threshold = threshold;
    }

    /** Saves a policy, new or changed. */
    public void save(Policy policy) {
        // TODO step 3: this adds a copy each time. Skip the same text, and replace the old parts.
        Map<String, Object> about = Map.of("policy", policy.name(), "audience", policy.audience());
        store.add(splitter.split(new Document(policy.text(), about)));
    }

    public void remove(String name) {
        store.delete(new FilterExpressionBuilder().eq("policy", name).build());
    }

    /** The parts for customers that fit best, or an empty list. */
    public List<Document> forCustomers(String question) {
        // TODO step 3: only parts for customers, and only if they are near enough
        return store.similaritySearch(SearchRequest.builder().query(question).topK(3).build());
    }
}
