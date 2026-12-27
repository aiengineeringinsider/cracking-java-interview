package lab19;

import static lab19.Estimates.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** The numbers of a URL shortener: 100 million new links in a month, and each link is read 100 times. */
class EstimatesTest {
    private static final long LINKS_PER_DAY = 100_000_000 / 30;

    @Test void writesAndReads() {
        assertEquals(39, perSecond(LINKS_PER_DAY), 0.5);
        assertEquals(3_858, perSecond(LINKS_PER_DAY * 100), 1);
    }

    @Test void tenYearsOfLinks() {
        long bytes = storage(LINKS_PER_DAY, 3_650, 500, 3);
        assertEquals("18 TB", size(bytes));
    }

    @Test void tooLargeForLongIsAnError() {
        assertThrows(ArithmeticException.class, () -> storage(5_000_000_000L, 36_500, 1_000_000, 3));
    }

    @Test void theLawOfLittle() {
        assertEquals(400, inside(20_000, 20), 0.001);              // 20,000 requests, 20 ms each
        assertEquals(1, inside(20, 50), 0.001);
    }

    @Test void serversWithAReserve() {
        assertEquals(8, servers(20_000, 5_000));
        assertEquals(2, servers(1, 5_000));                        // One is never enough
    }

    @Test void theCodeIsShortButNotTooShort() {
        long links = LINKS_PER_DAY * 3_650;                        // 12 billion
        assertEquals(7, codeLength(links));
        assertEquals(2, codeLength(38));                           // 62 * 62 = 3,844
    }

    @Test void fiveServicesInARow() {
        assertEquals(99.5, allOf(99.9, 99.9, 99.9, 99.9, 99.9), 0.01);
    }

    @Test void minutesWithoutService() {
        assertEquals(43.2, minutesOff(99.9), 0.01);
        assertEquals(216, minutesOff(99.5), 0.1);
    }

    @Test void sizesThatAPersonCanSay() {
        assertEquals("740 KB", size(740_000));
        assertEquals("3.9 GB", size(3_900_000_000.0));
        assertEquals("12 B", size(12));
    }
}
