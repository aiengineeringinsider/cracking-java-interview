package lab05;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import lab05.Classics.*;
import org.junit.jupiter.api.Test;

class ClassicsTest {
    @Test void p16_orders() {
        assertEquals(List.of(List.of(1, 2, 3), List.of(1, 3, 2), List.of(2, 1, 3), List.of(2, 3, 1),
            List.of(3, 1, 2), List.of(3, 2, 1)), Classics.orders(List.of(1, 2, 3)));
        assertEquals(List.of(List.of()), Classics.orders(List.of()));
        assertEquals(720, new HashSet<>(Classics.orders(List.of(1, 2, 3, 4, 5, 6))).size());
    }

    @Test void p17_groupsWithSum() {
        int[] prices = {7, 2, 3, 6};
        assertEquals(Set.of(List.of(2, 2, 3), List.of(7)), new HashSet<>(Classics.groupsWithSum(prices, 7)));
        assertArrayEquals(new int[] {7, 2, 3, 6}, prices);           // The input does not change
        assertEquals(List.of(), Classics.groupsWithSum(new int[] {2}, 3));
        assertEquals(3, Classics.groupsWithSum(new int[] {2, 3, 5}, 8).size());
    }

    @Test void p18_containsWord() {
        char[][] board = {"ABCE".toCharArray(), "SFCS".toCharArray(), "ADEE".toCharArray()};
        assertTrue(Classics.containsWord(board, "ABCCED"));
        assertTrue(Classics.containsWord(board, "SEE"));
        assertFalse(Classics.containsWord(board, "ABCB"));           // The B is used already
        assertEquals("ABCE", new String(board[0]));
    }

    static Node list(int... values) {
        Node head = null;
        for (int i = values.length - 1; i >= 0; i--) head = new Node(values[i], head);
        return head;
    }

    @Test void p19_fromTheEnd() {
        assertEquals(4, Classics.fromTheEnd(list(1, 2, 3, 4, 5), 2).value);
        assertEquals(1, Classics.fromTheEnd(list(1, 2, 3), 3).value);
        assertNull(Classics.fromTheEnd(list(1, 2, 3), 4));
        assertNull(Classics.fromTheEnd(null, 1));
    }

    @Test void p20_circleStart() {
        assertNull(Classics.circleStart(list(1, 2, 3)));
        assertNull(Classics.circleStart(null));
        for (int before = 0; before < 6; before++) {
            for (int inCircle = 1; inCircle < 6; inCircle++) {
                Node last = new Node(0, null), start = last;
                for (int i = 1; i < inCircle; i++) start = new Node(i, start);
                last.next = start;
                Node head = start;
                for (int i = 0; i < before; i++) head = new Node(100 + i, head);
                assertSame(start, Classics.circleStart(head), before + " before, " + inCircle + " in the circle");
            }
        }
    }

    @Test void p21_friendGroups() {
        assertEquals(2, Classics.friendGroups(5, new int[][] {{0, 1}, {1, 2}, {3, 4}}));
        assertEquals(1, Classics.friendGroups(4, new int[][] {{0, 1}, {2, 3}, {1, 3}, {0, 2}}));
        assertEquals(3, Classics.friendGroups(3, new int[0][]));
        int people = 200_000;                                        // Too slow without the shorter way
        int[][] chain = new int[people - 1][];
        for (int i = 0; i < chain.length; i++) chain[i] = new int[] {0, i + 1};
        assertEquals(1, assertTimeoutPreemptively(java.time.Duration.ofSeconds(5),
            () -> Classics.friendGroups(people, chain)));
    }

    @Test void p22_suggestions() {
        var titles = new Suggestions();
        for (var t : List.of("dune", "dune messiah", "dubliners", "emma")) titles.add(t);
        assertEquals(List.of("dubliners", "dune", "dune messiah"), titles.startingWith("du", 10));
        assertEquals(List.of("dubliners", "dune"), titles.startingWith("du", 2));
        assertEquals(List.of(), titles.startingWith("x", 5));
        assertEquals(4, titles.startingWith("", 10).size());
    }

    @Test void p23_fastestWay() {
        var roads = List.of(new Road(0, 1, 10), new Road(0, 2, 3), new Road(2, 1, 4), new Road(1, 3, 2),
            new Road(2, 3, 20));
        assertEquals(9, Classics.fastestWay(4, roads, 0, 3));
        assertEquals(0, Classics.fastestWay(4, roads, 2, 2));
        assertEquals(-1, Classics.fastestWay(4, roads, 3, 0));       // The roads have one direction
    }

    @Test void p24_longestCommon() {
        assertEquals("ace", Classics.longestCommon("abcde", "ace"));
        assertEquals("", Classics.longestCommon("abc", "xyz"));
        assertEquals("", Classics.longestCommon("", "abc"));
        assertEquals(4, Classics.longestCommon("AGGTAB", "GXTXAYB").length());
    }

    @Test void p25_mostMeetings() {
        int[][] meetings = {{8, 18}, {9, 10}, {10, 11}, {10, 12}, {13, 14}};
        assertEquals(3, Classics.mostMeetings(meetings));
        assertArrayEquals(new int[] {8, 18}, meetings[0]);           // The input does not change
        assertEquals(0, Classics.mostMeetings(new int[0][]));
        // Compare with the slow and obvious solution
        var random = new Random(7);
        for (int round = 0; round < 500; round++) {
            int[][] some = new int[random.nextInt(9)][];
            for (int i = 0; i < some.length; i++) {
                int start = random.nextInt(12);
                some[i] = new int[] {start, start + 1 + random.nextInt(5)};
            }
            assertEquals(tryAll(some), Classics.mostMeetings(some));
        }
    }

    private int tryAll(int[][] meetings) {
        int best = 0;
        for (int group = 0; group < 1 << meetings.length; group++) {
            boolean fits = true;
            for (int i = 0; i < meetings.length; i++)
                for (int j = i + 1; j < meetings.length; j++)
                    if ((group >> i & 1) == 1 && (group >> j & 1) == 1
                        && meetings[i][0] < meetings[j][1] && meetings[j][0] < meetings[i][1]) fits = false;
            if (fits) best = Math.max(best, Integer.bitCount(group));
        }
        return best;
    }
}
