// java @target/lab-24 model-runs/PolicySearch.java [address] [model]
import java.nio.file.*;
import org.springframework.ai.document.*;
import org.springframework.ai.embedding.*;
import org.springframework.ai.openai.*;

/** How good is the search of Lab 24? 16 questions with an answer in our rules, and 10 without. */
String[][] questions = {
    {"returns", "Can I send a book back after three weeks?"},
    {"returns", "How long do I wait for my money after a return?"},
    {"returns", "The cover is torn. Who pays for the postage?"},
    {"returns", "I wrote my name into the book. Can I still give it back?"},
    {"ebooks", "I read half of the ebook and do not like it. Can I have my money back?"},
    {"ebooks", "Can my wife read the same ebook on her tablet?"},
    {"ebooks", "I already copied it to my Kindle. Can I return it?"},
    {"delivery", "When does my parcel arrive?"},
    {"delivery", "Do you ship to Portugal?"},
    {"delivery", "What does shipping cost for one book of 12 euros?"},
    {"delivery", "Two weeks, and still no parcel. What now?"},
    {"payment", "Do you take Visa?"},
    {"payment", "Why is there no charge on my card yet?"},
    {"payment", "Is my voucher from last year still good?"},
    {"orders", "I moved to a new flat. Can you change where the order goes?"},
    {"orders", "I changed my mind five minutes after I ordered."},
    {"-", "Do you sell coffee?"},
    {"-", "What is the best book about Kafka?"},
    {"-", "How is the weather tomorrow?"},
    {"-", "Can I work in your shop?"},
    {"-", "When do you open on Sunday?"},
    {"-", "Do you buy used books?"},
    {"-", "Can an author sign my copy?"},
    {"-", "Who is the owner of the shop?"},
    {"-", "How do I reset my password?"},
    {"-", "Do you print posters?"}};

void main(String[] args) throws Exception {
    String address = args.length > 0 ? args[0] : "http://localhost:8092/v1";
    String name = args.length > 1 ? args[1] : "local";
    var docs = new ArrayList<Document>();
    var folder = Path.of("lab-24-book-assistant", "solution", "policies");
    for (var policy : List.of("returns", "ebooks", "delivery", "payment", "orders")) {
        var text = Files.readString(folder.resolve(policy + ".md")).split("\n", 2)[1].strip();
        docs.add(new Document(text, Map.of("policy", policy, "audience", "customer",
            "version", UUID.nameUUIDFromBytes(text.getBytes()).toString())));
    }
    var options = OpenAiEmbeddingOptions.builder().baseUrl(address).apiKey("none").model(name).build();
    measure("Default: metadata is a part of the text", model(MetadataMode.EMBED, options), docs, "");
    var plain = model(MetadataMode.NONE, options);
    measure("metadata-mode: none", plain, docs, "");
    var titled = docs.stream().map(d -> new Document("title: none | text: " + d.getText(), d.getMetadata())).toList();
    measure("none, and the two starts that this model was trained with", plain, titled, "task: search result | query: ");
}

EmbeddingModel model(MetadataMode mode, OpenAiEmbeddingOptions options) {
    return OpenAiEmbeddingModel.builder().metadataMode(mode).options(options).build();
}

void measure(String title, EmbeddingModel model, List<Document> docs, String start) {
    var vectors = model.embed(docs, EmbeddingOptions.builder().build(), new TokenCountBatchingStrategy());
    int first = 0;
    var good = new ArrayList<Double>();
    var none = new ArrayList<Double>();
    var details = new StringBuilder();
    for (var question : questions) {
        var vector = model.embed(start + question[1]);
        int best = 0;
        for (int i = 1; i < docs.size(); i++) if (cosine(vector, vectors.get(i)) > cosine(vector, vectors.get(best))) best = i;
        double score = cosine(vector, vectors.get(best));
        String found = (String) docs.get(best).getMetadata().get("policy");
        if (question[0].equals("-")) none.add(score);
        else {
            for (int i = 0; i < docs.size(); i++)
                if (docs.get(i).getMetadata().get("policy").equals(question[0])) good.add(cosine(vector, vectors.get(i)));
            if (found.equals(question[0])) first++;
        }
        details.append(String.format(Locale.ROOT, "   %.2f %-9s %-9s %s%n", score, question[0], found, question[1]));
    }
    IO.println("== " + title);
    IO.println("   Right rule in first place: " + first + " of " + good.size());
    for (double limit = 0.35; limit < 0.81; limit += 0.05) {
        double border = limit;
        IO.println(String.format(Locale.ROOT, "   threshold %.2f: right rule passes %2d of %d, questions without a rule pass %2d of %d",
            limit, good.stream().filter(s -> s >= border).count(), good.size(),
            none.stream().filter(s -> s >= border).count(), none.size()));
    }
    IO.print(details);
}

/** 1.0 for the same direction, 0 for no relation. */
double cosine(float[] a, float[] b) {
    double dot = 0, x = 0, y = 0;
    for (int i = 0; i < a.length; i++) { dot += a[i] * b[i]; x += a[i] * a[i]; y += b[i] * b[i]; }
    return dot / Math.sqrt(x * y);
}
