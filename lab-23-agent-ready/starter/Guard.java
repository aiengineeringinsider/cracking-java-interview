package lab23;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Runs before each edit and each command of a coding agent. The exit code 2 stops the action. */
public class Guard {
    /** The reason why the action must not run, or nothing. */
    public static Optional<String> reasonToStop(String json, Path project) {
        // TODO: stop an edit of an existing migration, an edit of .env, a forced push, and skipped tests.
        // TODO: stop also if you cannot read the call.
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
