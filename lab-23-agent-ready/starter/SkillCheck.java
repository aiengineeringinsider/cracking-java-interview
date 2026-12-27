package lab23;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Checks the skills of a project before each commit, as you check code. */
public class SkillCheck {
    static final int MAX_LINES = 500, MAX_NAME = 64, MAX_DESCRIPTION = 1024;

    public static List<String> problems(Path skill) throws IOException {
        // TODO: check the name, the description, the length, and the links to other files.
        return List.of("TODO: check " + skill.getFileName());
    }

    public static void main(String[] args) throws IOException {
        var problems = new ArrayList<String>();
        try (var folders = Files.list(Path.of(args[0]))) {
            for (Path skill : folders.filter(Files::isDirectory).sorted().toList()) problems.addAll(problems(skill));
        }
        problems.forEach(System.err::println);
        System.exit(problems.isEmpty() ? 0 : 1);
    }
}
