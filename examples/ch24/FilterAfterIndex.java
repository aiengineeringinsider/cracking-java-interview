// java @target/lab-24 examples/ch24/FilterAfterIndex.java
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.ai.vectorstore.*;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

void main() throws Exception {
    var image = DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres");
    try (var postgres = new PostgreSQLContainer(image)) {
        postgres.start();
        var one = new SingleConnectionDataSource(postgres.getJdbcUrl(), "test", "test", true);
        var db = new JdbcTemplate(one);
        var store = PgVectorStore.builder(db, new Angles()).dimensions(3).initializeSchema(true).build();
        store.afterPropertiesSet();
        // 60,000 texts for staff are near the question. 1,000 texts for customers are farther away.
        db.execute("""
            insert into vector_store (content, metadata, embedding)
            select 'text', '{"audience":"staff"}', array[cos(a), sin(a), 0]::vector
            from (select random() * 0.4 as a from generate_series(1, 60000))""");
        db.execute("""
            insert into vector_store (content, metadata, embedding)
            select 'text', '{"audience":"customer"}', array[cos(a), sin(a), 0]::vector
            from (select 0.5 + i * 0.0001 as a from generate_series(1, 1000) i)""");
        db.execute("analyze vector_store");

        // part: the three searches
        IO.println("Found: " + search(store));                  // => Found: 0

        db.execute("set hnsw.max_scan_tuples = 100000");
        IO.println("With a longer walk: " + search(store));     // => With a longer walk: 3
        db.execute("reset hnsw.max_scan_tuples");

        db.execute("""
            create index for_customers on vector_store using hnsw (embedding vector_cosine_ops)
            where metadata::jsonb @@ '$.audience == "customer"'::jsonpath""");
        IO.println("With its own index: " + search(store));     // => With its own index: 3
        // end
        one.destroy();
    }
}

int search(VectorStore store) {
    return store.similaritySearch(SearchRequest.builder().query("0").topK(3)
        .filterExpression("audience == 'customer'").build()).size();
}

/** The text is an angle, so we can put each text where we want it. */
static class Angles implements EmbeddingModel {
    @Override public float[] embed(Document document) { return new float[] {1, 0, 0}; }

    @Override public EmbeddingResponse call(EmbeddingRequest request) {
        double a = Double.parseDouble(request.getInstructions().getFirst());
        return new EmbeddingResponse(List.of(new Embedding(new float[] {(float) Math.cos(a), (float) Math.sin(a), 0}, 0)));
    }
}
