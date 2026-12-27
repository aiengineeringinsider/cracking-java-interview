package lab22;

import java.time.Instant;

/** Builds the text that the model gets. What changes often comes last. */
public class Prompt {

    public static String system(String projectRules, Skills skills) {
        return "Time: " + Instant.now() + "\n" + """
            You are a coding agent. You work in one Java project, and you change it only with your tools.
            Read a file before you change it. Run the tests after each change.
            Stop when the tests pass, and say in one sentence what you changed.

            # Rules of the project
            %s
            # Skills. Load one with the tool "skill" if its description fits the task.
            %s
            """.formatted(projectRules, skills.list());
    }

    /** The four lines of a good task. TODO: is the time in the right place? */
    public static String task(String goal, String reason, String check, Instant now) {
        return "Goal: %s%nReason: %s%nCheck: %s%n(Time: %s)".formatted(goal, reason, check, now);
    }
}
