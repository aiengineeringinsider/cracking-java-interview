package lab01;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import lab01.StudyPlan.Rating;
import org.junit.jupiter.api.Test;

class StudyPlanTest {
    @Test void readsLinesAndIgnoresEmptyOnes() {
        var ratings = StudyPlan.parse(List.of("chapter,topic,score", "3, HashMap internals ,1", "", "4,GC,0"));
        assertEquals(List.of(new Rating(3, "HashMap internals", 1), new Rating(4, "GC", 0)), ratings);
    }

    @Test void refusesAScoreThatIsNotInTheScale() {
        assertThrows(IllegalArgumentException.class, () -> new Rating(1, "x", 3));
        assertThrows(IllegalArgumentException.class, () -> new Rating(1, "x", -1));
    }

    @Test void namesTheLineThatIsBad() {
        for (var bad : List.of("3,GC,many", "3,GC", "3,GC,9")) {
            var error = assertThrows(IllegalArgumentException.class,
                () -> StudyPlan.parse(List.of("chapter,topic,score", "2,ok,1", bad)));
            assertTrue(error.getMessage().contains("line 3"), error.getMessage());
        }
    }

    @Test void putsTheWeakestChapterFirst() {
        var ratings = List.of(new Rating(2, "a", 2), new Rating(2, "b", 0),
            new Rating(3, "c", 0), new Rating(4, "d", 1));
        assertEquals(List.of(3, 2, 4), StudyPlan.readFirst(ratings, 10));
    }

    @Test void leavesOutKnownChaptersAndObeysTheLimit() {
        var ratings = List.of(new Rating(5, "a", 2), new Rating(9, "b", 1), new Rating(8, "c", 1));
        assertEquals(List.of(8), StudyPlan.readFirst(ratings, 1));
        assertEquals(List.of(8, 9), StudyPlan.readFirst(ratings, 5));
        assertEquals(List.of(), StudyPlan.readFirst(List.of(), 5));
    }
}
