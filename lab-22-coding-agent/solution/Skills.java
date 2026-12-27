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

    /** One line for each skill. This text is part of the system prompt. */
    public String list() {
        return skills.values().stream().map(s -> "- " + s.name() + ": " + s.description())
            .collect(Collectors.joining("\n"));
    }

    public Tool tool() {
        String description = "Loads the instructions of one skill.";
        return new Tool("skill", description, List.of("name"), false, a -> {
            Skill skill = skills.get(a.get("name"));
            if (skill == null) throw new IOException("There is no skill " + a.get("name"));
            return skill.body();
        });
    }
}
