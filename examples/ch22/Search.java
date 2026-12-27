// The vectors come from a real model (EmbeddingGemma). model-runs/Vectors.java made the file.
import java.nio.file.*;

record Text(String text, double[] vector) {}

Text read(String line) {
    var parts = line.split("\t");
    return new Text(parts[0], Arrays.stream(parts[1].split(" ")).mapToDouble(Double::parseDouble).toArray());
}

/** 1 for the same direction, and 0 for two texts with nothing in common. */
double cosine(double[] a, double[] b, int numbers) {
    double both = 0, aa = 0, bb = 0;
    for (int i = 0; i < numbers; i++) {
        both += a[i] * b[i];
        aa += a[i] * a[i];
        bb += b[i] * b[i];
    }
    return both / Math.sqrt(aa * bb);
}

String best(Text question, List<Text> notes, int numbers) {
    return Collections.max(notes, Comparator.comparingDouble(
        n -> cosine(n.vector(), question.vector(), numbers))).text().split("[,.]")[0];
}

void main() throws IOException {
    var lines = Files.readAllLines(Path.of("examples/ch22/vectors.txt"));
    var all = lines.stream().map(this::read).toList();
    var notes = all.stream().filter(t -> !t.text().startsWith("? ")).toList();
    for (var question : all.stream().filter(t -> t.text().startsWith("? ")).toList()) {
        IO.println(question.text());
        IO.println("768 numbers: " + best(question, notes, 768));
        IO.println("128 numbers: " + best(question, notes, 128));
    }
    // => ? Why do threads hang when the database is busy?
    // => 768 numbers: The pool has ten connections
    // => 128 numbers: Flyway runs at the start
    // => ? How do we stop a user from reading somebody else's purchases?
    // => 768 numbers: Each customer sees only her own orders
    // => 128 numbers: Each customer sees only her own orders
    // => ? Can I edit an old SQL script?
    // => 768 numbers: Flyway runs at the start
    // => 128 numbers: We delete a book only in the evening
}
