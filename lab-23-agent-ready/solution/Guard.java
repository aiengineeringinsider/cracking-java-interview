package lab23;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Runs before each edit and each command of a coding agent. The exit code 2 stops the action. */
public class Guard {
    private static final Pattern MIGRATION = Pattern.compile("V[0-9._]+__.+\\.sql");
    private static final Pattern NEVER = Pattern.compile(
        "git\\s+push\\b.*(--force\\b|-f\\b)|-DskipTests|-Dmaven\\.test\\.skip");

    /** The reason why the action must not run, or nothing. */
    public static Optional<String> reasonToStop(String json, Path project) {
        String tool = field(json, "tool_name");
        if (tool == null) return Optional.of("The guard cannot read the call"); // In doubt, stop
        if (tool.equals("Bash")) {
            String command = field(json, "command");
            return command != null && !NEVER.matcher(command).find() ? Optional.empty()
                : Optional.of("This command is not allowed. Repair the tests, or ask the user");
        }
        if (!Set.of("Edit", "Write").contains(tool)) return Optional.empty();

        String name = field(json, "file_path");
        if (name == null) return Optional.of("The guard cannot read the path");
        Path file = project.resolve(name).normalize();
        String last = file.getFileName().toString();
        if (last.matches("\\.env(\\..*)?")) return Optional.of(last + " has secrets");
        if (MIGRATION.matcher(last).matches() && Files.exists(file))
            return Optional.of(last + " ran already in a database. Write a new migration");
        return Optional.empty();
    }

    /** Reads one text field. A quote inside another value has a backslash, so it does not match. */
    static String field(String json, String name) {
        var m = Pattern.compile("(?<!\\\\)\"" + name + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\") : null;
    }

    public static void main(String[] args) throws IOException {
        String json = new String(System.in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        reasonToStop(json, Path.of("").toAbsolutePath()).ifPresent(reason -> {
            System.err.println("Stopped by Guard.java: " + reason + ".");       // The model reads this
            System.exit(2);
        });
    }
}
