import java.nio.file.*;

/** Sorts a file with only a part of it in memory. */
void sort(Path in, Path out, int linesInMemory) throws IOException {
    var parts = new ArrayList<Path>();
    try (var reader = Files.newBufferedReader(in)) {
        var lines = new ArrayList<String>();
        for (String line; (line = reader.readLine()) != null || !lines.isEmpty(); ) {
            if (line != null) lines.add(line);
            if (line != null && lines.size() < linesInMemory) continue;
            Collections.sort(lines);
            parts.add(Files.write(Files.createTempFile("part", ".txt"), lines));
            lines.clear();
        }
    }
    record Head(String line, BufferedReader rest) {}
    var heads = new PriorityQueue<Head>(Comparator.comparing(Head::line));
    for (var part : parts) {
        var reader = Files.newBufferedReader(part);
        heads.add(new Head(reader.readLine(), reader));
    }
    try (var writer = Files.newBufferedWriter(out)) {
        while (!heads.isEmpty()) {                             // One line of each part in memory
            var head = heads.poll();
            writer.write(head.line() + "\n");
            String next = head.rest().readLine();
            if (next != null) heads.add(new Head(next, head.rest()));
            else head.rest().close();
        }
    }
    for (var part : parts) Files.delete(part);
    IO.println(parts.size() + " parts");
}

void main() throws IOException {
    Path in = Files.createTempFile("in", ".txt"), out = Files.createTempFile("out", ".txt");
    var random = new Random(1);
    try (var writer = Files.newBufferedWriter(in)) {
        for (int i = 0; i < 2_000_000; i++) writer.write("%016x\n".formatted(random.nextLong()));
    }
    sort(in, out, 100_000);                                    // => 20 parts
    long count = 0;
    boolean sorted = true;
    try (var reader = Files.newBufferedReader(out)) {
        String before = "";
        for (String line; (line = reader.readLine()) != null; before = line, count++)
            sorted &= before.compareTo(line) <= 0;
    }
    IO.println(count + " lines, sorted: " + sorted);           // => 2000000 lines, sorted: true
    Files.delete(in);
    Files.delete(out);
}
