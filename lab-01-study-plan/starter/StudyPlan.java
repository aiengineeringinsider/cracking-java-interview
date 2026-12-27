package lab01;

import java.nio.file.*;
import java.util.*;

/** Changes a self-test into a list of chapters to read first. */
public final class StudyPlan {
    public static final int KNOWN = 2;                    // 0: no, 1: partly, 2: yes

    public record Rating(int chapter, String topic, int score) {
        // TODO: refuse a score that is not 0, 1, or 2
    }

    private StudyPlan() {}

    /** Reads lines of the form chapter,topic,score. The first line is the header. */
    public static List<Rating> parse(List<String> lines) {
        throw new UnsupportedOperationException("TODO: parse");
    }

    /** Chapters that you do not fully know, the weakest first, then by number. */
    public static List<Integer> readFirst(List<Rating> ratings, int limit) {
        throw new UnsupportedOperationException("TODO: readFirst");
    }

    static void main(String[] args) throws Exception {
        var file = Path.of(args.length > 0 ? args[0] : "lab-01-study-plan/self-test.csv");
        var ratings = parse(Files.readAllLines(file));
        IO.println("Read these chapters first: " + readFirst(ratings, 5));
    }
}
