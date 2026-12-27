package lab22;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** Four tools for one folder. Nothing outside of this folder is visible. */
public class Workspace {
    private final Path root;

    public Workspace(Path root) throws IOException { this.root = root.toRealPath(); }

    public List<Tool> tools() {
        return List.of(
            new Tool("list_files", "Lists the files of the project.", List.of(), false, a -> list()),
            new Tool("read_file", "Returns the text of one file.", List.of("file"), false,
                a -> Files.readString(inside(a.get("file")))),
            new Tool("edit_file", "Replaces old_text with new_text. old_text must occur exactly once.",
                List.of("file", "old_text", "new_text"), true,
                a -> edit(inside(a.get("file")), a.get("old_text"), a.get("new_text"))),
            new Tool("run_tests", "Compiles the project and runs its tests.", List.of(), false, a -> test()));
    }

    /** The model can write any path, also "../../.ssh/id_rsa" or a link that goes out. */
    Path inside(String name) throws IOException {
        Path file = root.resolve(name).normalize();
        if (file.startsWith(root)) {
            if (!Files.exists(file)) throw new IOException("There is no file " + name);
            if (file.toRealPath().startsWith(root)) return file;         // After the links
        }
        throw new IOException(name + " is outside of the project");
    }

    private String list() throws IOException {
        try (var files = Files.walk(root)) {
            return files.filter(Files::isRegularFile).map(f -> root.relativize(f).toString())
                .sorted().collect(Collectors.joining("\n"));
        }
    }

    private String edit(Path file, String oldText, String newText) throws IOException {
        String text = Files.readString(file);
        int first = text.indexOf(oldText);
        if (oldText.isEmpty() || first < 0) throw new IOException("old_text is not in the file. Read it again.");
        if (text.indexOf(oldText, first + 1) >= 0) throw new IOException("old_text occurs more than once.");
        Files.writeString(file, text.substring(0, first) + newText + text.substring(first + oldText.length()));
        return "Changed " + root.relativize(file);
    }

    /** A real process with a time limit. The code that it starts was written by the model. */
    public String test() throws IOException, InterruptedException {
        Path log = Files.createTempFile("agent", ".log");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var process = new ProcessBuilder(java, "-ea", "CartTest.java").directory(root.toFile())
            .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        boolean ended = process.waitFor(30, TimeUnit.SECONDS);
        if (!ended) process.destroyForcibly();
        String output = Files.readString(log);
        Files.delete(log);
        if (!ended) return "FAILED: no end after 30 seconds\n" + output;
        return (process.exitValue() == 0 ? "PASSED\n" : "FAILED\n") + output;
    }
}
