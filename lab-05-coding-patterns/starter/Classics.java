package lab05;

import java.util.*;

/** Backtracking, linked lists, union-find, a prefix tree, and two more tables. */
public final class Classics {
    public static final class Node {
        public final int value;
        public Node next;
        public Node(int value, Node next) { this.value = value; this.next = next; }
    }

    public record Road(int from, int to, int minutes) {}

    private Classics() {}

    /** 16. All orders of the numbers. All numbers are different. */
    public static List<List<Integer>> orders(List<Integer> numbers) {
        throw new UnsupportedOperationException("TODO: orders");
    }

    /** 17. All groups of prices with the sum. The prices are positive, different, and usable again. */
    public static List<List<Integer>> groupsWithSum(int[] prices, int sum) {
        throw new UnsupportedOperationException("TODO: groupsWithSum");
    }

    /** 18. True if the word is a path of touching letters, and no cell is used two times. */
    public static boolean containsWord(char[][] board, String word) {
        throw new UnsupportedOperationException("TODO: containsWord");
    }

    /** 19. The k-th node from the end, or null if the list is too short. k starts at 1. */
    public static Node fromTheEnd(Node head, int k) {
        throw new UnsupportedOperationException("TODO: fromTheEnd");
    }

    /** 20. The node where the circle of the list starts, or null. No extra memory. */
    public static Node circleStart(Node head) {
        throw new UnsupportedOperationException("TODO: circleStart");
    }

    /** 21. The number of groups of friends. Friends of friends are in the same group. */
    public static int friendGroups(int people, int[][] friends) {
        throw new UnsupportedOperationException("TODO: friendGroups");
    }

    /** 22. The words with the given start, by alphabet, and not more than the limit. */
    public static final class Suggestions {
        public void add(String word) {
            throw new UnsupportedOperationException("TODO: add");
        }

        public List<String> startingWith(String start, int limit) {
            throw new UnsupportedOperationException("TODO: startingWith");
        }
    }

    /** 23. The minutes of the fastest way, or -1. No road has negative minutes. */
    public static int fastestWay(int cities, List<Road> roads, int start, int goal) {
        throw new UnsupportedOperationException("TODO: fastestWay");
    }

    /** 24. The longest text that is in both texts in this order, with gaps. */
    public static String longestCommon(String a, String b) {
        throw new UnsupportedOperationException("TODO: longestCommon");
    }

    /** 25. The largest number of meetings {start, end} that fit into one room. 9-10 and 10-11 fit. */
    public static int mostMeetings(int[][] meetings) {
        throw new UnsupportedOperationException("TODO: mostMeetings");
    }
}
