package lab01;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/** Changes a self-test into a list of chapters to read first. */
public final class StudyPlan {
    public static final int KNOWN = 2;                    // 0: no, 1: partly, 2: yes

    public record Rating(int chapter, String topic, int score) {
        public Rating {
            if (score < 0 || score > KNOWN)
                throw new IllegalArgumentException("score must be 0, 1, or 2, not " + score);
        }
    }

    private StudyPlan() {}

    /** Reads lines of the form chapter,topic,score. The first line is the header. */
    public static List<Rating> parse(List<String> lines) {
        var ratings = new ArrayList<Rating>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            String[] cells = lines.get(i).split(",");
            try {
                ratings.add(new Rating(Integer.parseInt(cells[0].strip()),
                    cells[1].strip(), Integer.parseInt(cells[2].strip())));
            } catch (RuntimeException e) {                // Say where the bad line is
                throw new IllegalArgumentException("line " + (i + 1) + ": " + lines.get(i), e);
            }
        }
        return List.copyOf(ratings);
    }

    /** Chapters that you do not fully know, the weakest first, then by number. */
    public static List<Integer> readFirst(List<Rating> ratings, int limit) {
        Map<Integer, Double> average = ratings.stream().collect(
            Collectors.groupingBy(Rating::chapter, Collectors.averagingInt(Rating::score)));
        return average.entrySet().stream()
            .filter(e -> e.getValue() < KNOWN)
            .sorted(Map.Entry.<Integer, Double>comparingByValue()
                .thenComparing(Map.Entry.comparingByKey()))
            .limit(limit)
            .map(Map.Entry::getKey)
            .toList();
    }

    static void main(String[] args) throws Exception {
        var file = Path.of(args.length > 0 ? args[0] : "lab-01-study-plan/self-test.csv");
        var ratings = parse(Files.readAllLines(file));
        IO.println("Read these chapters first: " + readFirst(ratings, 5));
    }
}
