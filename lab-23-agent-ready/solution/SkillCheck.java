package lab23;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

/** Checks the skills of a project before each commit, as you check code. */
public class SkillCheck {
    static final int MAX_LINES = 500, MAX_NAME = 64, MAX_DESCRIPTION = 1024;

    public static List<String> problems(Path skill) throws IOException {
        var problems = new ArrayList<String>();
        String folder = skill.getFileName().toString();
        String[] parts = Files.readString(skill.resolve("SKILL.md")).split("(?m)^---\\R", 3);
        if (parts.length < 3 || !parts[0].isEmpty()) return List.of(folder + ": no head between two lines with ---");

        var head = new HashMap<String, String>();
        parts[1].lines().filter(l -> l.matches("[a-z-]+: .+"))
            .forEach(l -> head.put(l.split(": ", 2)[0], l.split(": ", 2)[1].strip()));
        String name = head.getOrDefault("name", ""), description = head.getOrDefault("description", "");
        if (!name.equals(folder)) problems.add(folder + ": the name is \"" + name + "\"");
        if (!name.matches("[a-z0-9]+(-[a-z0-9]+)*") || name.length() > MAX_NAME)
            problems.add(folder + ": use small letters, digits, and single hyphens for the name");
        if (description.isEmpty() || description.length() > MAX_DESCRIPTION)
            problems.add(folder + ": the description needs 1 to " + MAX_DESCRIPTION + " characters");
        else if (!Pattern.compile("(?i)\\buse\\b").matcher(description).find())
            problems.add(folder + ": the description does not say when to use the skill");

        if (parts[2].lines().count() > MAX_LINES)
            problems.add(folder + ": more than " + MAX_LINES + " lines. Move details to other files");
        var link = Pattern.compile("\\]\\((?!https?:|#)([^)]+)\\)").matcher(parts[2]);
        while (link.find())
            if (!Files.exists(skill.resolve(link.group(1))))
                problems.add(folder + ": " + link.group(1) + " does not exist");
        return problems;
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
