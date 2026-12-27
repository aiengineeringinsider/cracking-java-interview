package lab05;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import lab05.Structures.Tree;
import org.junit.jupiter.api.Test;

class PatternsTest {
    @Test void p01_pairWithSum() {
        assertArrayEquals(new int[] {1, 3}, Windows.pairWithSum(new int[] {1, 3, 4, 8}, 11));
        assertArrayEquals(new int[0], Windows.pairWithSum(new int[] {1, 3}, 5));
        assertArrayEquals(new int[0], Windows.pairWithSum(new int[] {2}, 4));
        assertArrayEquals(new int[0], Windows.pairWithSum(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}, -2));
    }

    @Test void p02_longestUnique() {
        assertEquals(3, Windows.longestUnique("abcabcbb"));
        assertEquals(2, Windows.longestUnique("abba"));
        assertEquals(0, Windows.longestUnique(""));
    }

    @Test void p03_shortestCover() {
        assertEquals("abc", Windows.shortestCover("aabcx", "bca"));
        assertEquals("BANC", Windows.shortestCover("ADOBECODEBANC", "ABC"));
        assertEquals("aa", Windows.shortestCover("abaa", "aa"));
        assertEquals("", Windows.shortestCover("a", "aa"));
    }

    @Test void p04_partsWithSum() {
        assertEquals(2, Windows.partsWithSum(new int[] {1, 1, 1}, 2));
        assertEquals(3, Windows.partsWithSum(new int[] {1, -1, 0}, 0));
        assertEquals(0, Windows.partsWithSum(new int[0], 0));
    }

    @Test void p05_daysUntilWarmer() {
        assertArrayEquals(new int[] {1, 1, 4, 2, 1, 1, 0, 0},
            Windows.daysUntilWarmer(new int[] {73, 74, 75, 71, 69, 72, 76, 73}));
        assertArrayEquals(new int[] {0, 0}, Windows.daysUntilWarmer(new int[] {5, 5}));
    }

    @Test void p06_firstAtLeast() {
        int[] sorted = {1, 3, 3, 7};
        assertEquals(1, Searching.firstAtLeast(sorted, 3));
        assertEquals(3, Searching.firstAtLeast(sorted, 4));
        assertEquals(4, Searching.firstAtLeast(sorted, 8));
        assertEquals(0, Searching.firstAtLeast(new int[0], 1));
    }

    @Test void p07_smallestTruck() {
        assertEquals(15, Searching.smallestTruck(new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5));
        assertEquals(10, Searching.smallestTruck(new int[] {10, 1}, 2));
        assertEquals(11, Searching.smallestTruck(new int[] {10, 1}, 1));
    }

    @Test void p08_topWords() {
        assertEquals(List.of("a", "b"), Searching.topWords(List.of("c", "b", "a", "a", "b"), 2));
        assertEquals(List.of("x"), Searching.topWords(List.of("x"), 5));
    }

    @Test void p09_mergeAll() {
        assertEquals(List.of(1, 1, 2, 5, 9),
            Searching.mergeAll(List.of(List.of(1, 5), List.of(), List.of(1, 2, 9))));
        assertEquals(List.of(), Searching.mergeAll(List.of()));
    }

    @Test void p10_joinMeetings() {
        int[][] input = {{8, 9}, {1, 3}, {2, 6}, {6, 7}};
        assertEquals("[[1, 7], [8, 9]]", Arrays.deepToString(Searching.joinMeetings(input).toArray()));
        assertEquals("[[8, 9], [1, 3], [2, 6], [6, 7]]", Arrays.deepToString(input), "the input changed");
        assertEquals("[[1, 9]]", Arrays.deepToString(Searching.joinMeetings(new int[][] {{1, 9}, {2, 3}}).toArray()));
    }

    @Test void p11_isSearchTree() {
        assertTrue(Structures.isSearchTree(new Tree(5, new Tree(2), new Tree(8))));
        assertFalse(Structures.isSearchTree(new Tree(5, new Tree(2, null, new Tree(6)), new Tree(8))));
        assertFalse(Structures.isSearchTree(new Tree(5, new Tree(5), null)));
        assertTrue(Structures.isSearchTree(new Tree(Integer.MAX_VALUE)));
        assertTrue(Structures.isSearchTree(null));
    }

    @Test void p12_levels() {
        assertEquals(List.of(List.of(1), List.of(2, 3), List.of(4)),
            Structures.levels(new Tree(1, new Tree(2), new Tree(3, new Tree(4), null))));
        assertEquals(List.of(), Structures.levels(null));
    }

    @Test void p13_islands() {
        assertEquals(3, Structures.islands("##..", "#..#", "...#", "#..."));
        assertEquals(2, Structures.islands("#.", ".#"));
        assertEquals(0, Structures.islands());
    }

    @Test void p14_taskOrder() {
        assertEquals(List.of(0, 1, 2), Structures.taskOrder(3, new int[][] {{0, 1}, {1, 2}}));
        assertEquals(List.of(), Structures.taskOrder(2, new int[][] {{0, 1}, {1, 0}}));
        assertEquals(2, Structures.taskOrder(2, new int[0][]).size());
    }

    @Test void p15_fewestCoins() {
        assertEquals(2, Structures.fewestCoins(new int[] {1, 3, 4}, 6));
        assertEquals(-1, Structures.fewestCoins(new int[] {2}, 3));
        assertEquals(0, Structures.fewestCoins(new int[] {2}, 0));
    }
}
