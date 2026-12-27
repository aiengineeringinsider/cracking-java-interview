package lab22;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/** The names and descriptions are always in the prompt. A body comes only when the model wants it. */
public class Skills {
    record Skill(String name, String description, String body) {}

    private final Map<String, Skill> skills = new TreeMap<>();

    /** Reads folder/name/SKILL.md. The part between the two lines with --- has the name and description. */
    public Skills(Path folder) throws IOException {
        try (var files = Files.find(folder, 2, (f, a) -> f.endsWith("SKILL.md"))) {
            for (Path file : files.toList()) {
                String[] parts = Files.readString(file).split("(?m)^---\\R", 3);
                if (parts.length < 3) throw new IOException(file + " has no head");
                var head = parts[1].lines().filter(l -> l.contains(": "))
                    .collect(Collectors.toMap(l -> l.split(": ", 2)[0], l -> l.split(": ", 2)[1]));
                skills.put(head.get("name"), new Skill(head.get("name"), head.get("description"), parts[2]));
            }
        }
    }

    /** This text is part of the system prompt. */
    public String list() {                                     // TODO: only the names and the descriptions
        return skills.values().stream().map(s -> "- " + s.name() + ": " + s.description() + "\n" + s.body())
            .collect(Collectors.joining("\n"));
    }

    public Tool tool() {
        // TODO: return the body of one skill
        return new Tool("skill", "Loads the instructions of one skill.", List.of("name"), false, a -> "");
    }
}
