package lab24;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.IntStream;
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
        var version = UUID.nameUUIDFromBytes(policy.toString().getBytes(StandardCharsets.UTF_8));
        if (isSaved(policy.name(), version)) return;            // No call to the model
        Map<String, Object> about = Map.of("policy", policy.name(),
            "audience", policy.audience(), "version", version.toString());
        var parts = splitter.split(new Document(policy.text(), about));
        var vectors = embeddings.embed(parts, EmbeddingOptions.builder().build(),
            new TokenCountBatchingStrategy());                  // Slow, so no transaction yet
        var rows = IntStream.range(0, parts.size())
            .mapToObj(i -> new EmbeddedDocument(parts.get(i), vectors.get(i))).toList();
        transaction.executeWithoutResult(status -> {
            remove(policy.name());                              // The old text had more parts?
            store.upsert(rows);
        });
    }

    public void remove(String name) {
        store.delete(new FilterExpressionBuilder().eq("policy", name).build());
    }

    /** The parts for customers that fit best, or an empty list. */
    public List<Document> forCustomers(String question) {
        return store.similaritySearch(SearchRequest.builder().query(question).topK(3)
            .similarityThreshold(threshold)
            .filterExpression(new FilterExpressionBuilder().eq("audience", "customer").build())
            .build());
    }

    private boolean isSaved(String name, UUID version) {
        return db.sql("""
            select exists (select from vector_store
            where metadata->>'policy' = ? and metadata->>'version' = ?)""")
            .params(name, version.toString()).query(Boolean.class).single();
    }
}
