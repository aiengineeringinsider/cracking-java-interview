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
        var result = new ArrayList<List<Integer>>();
        addOrders(numbers, new LinkedHashSet<>(), result);
        return result;
    }

    private static void addOrders(List<Integer> numbers, LinkedHashSet<Integer> path,
                                  List<List<Integer>> result) {
        if (path.size() == numbers.size()) { result.add(List.copyOf(path)); return; }
        for (int number : numbers) {
            if (!path.add(number)) continue;              // Choose
            addOrders(numbers, path, result);             // Explore
            path.remove(number);                          // Undo
        }
    }

    /** 17. All groups of prices with the sum. The prices are positive, different, and usable again. */
    public static List<List<Integer>> groupsWithSum(int[] prices, int sum) {
        int[] sorted = prices.clone();
        Arrays.sort(sorted);
        var result = new ArrayList<List<Integer>>();
        addGroups(sorted, 0, sum, new ArrayDeque<>(), result);
        return result;
    }

    private static void addGroups(int[] sorted, int first, int rest, Deque<Integer> path,
                                  List<List<Integer>> result) {
        if (rest == 0) { result.add(List.copyOf(path)); return; }
        for (int i = first; i < sorted.length && sorted[i] <= rest; i++) {
            path.addLast(sorted[i]);
            addGroups(sorted, i, rest - sorted[i], path, result);    // i, not 0: no group in two orders
            path.removeLast();
        }
    }

    /** 18. True if the word is a path of touching letters, and no cell is used two times. */
    public static boolean containsWord(char[][] board, String word) {
        for (int row = 0; row < board.length; row++)
            for (int column = 0; column < board[row].length; column++)
                if (wordFrom(board, word, 0, row, column)) return true;
        return false;
    }

    private static boolean wordFrom(char[][] board, String word, int index, int row, int column) {
        if (index == word.length()) return true;
        if (row < 0 || row == board.length || column < 0 || column == board[row].length
                || board[row][column] != word.charAt(index)) return false;
        char letter = board[row][column];
        board[row][column] = 0;                           // This path uses the cell
        boolean found = wordFrom(board, word, index + 1, row + 1, column)
            || wordFrom(board, word, index + 1, row - 1, column)
            || wordFrom(board, word, index + 1, row, column + 1)
            || wordFrom(board, word, index + 1, row, column - 1);
        board[row][column] = letter;                      // The next path can use it
        return found;
    }

    /** 19. The k-th node from the end, or null if the list is too short. k starts at 1. */
    public static Node fromTheEnd(Node head, int k) {
        Node ahead = head;
        for (int i = 0; i < k; i++) {
            if (ahead == null) return null;
            ahead = ahead.next;
        }
        Node behind = head;                               // Always k nodes behind
        while (ahead != null) { ahead = ahead.next; behind = behind.next; }
        return behind;
    }

    /** 20. The node where the circle of the list starts, or null. No extra memory. */
    public static Node circleStart(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow != fast) continue;
            slow = head;                                  // Now the way is equally long
            while (slow != fast) { slow = slow.next; fast = fast.next; }
            return slow;
        }
        return null;
    }

    /** 21. The number of groups of friends. Friends of friends are in the same group. */
    public static int friendGroups(int people, int[][] friends) {
        int[] parent = new int[people];
        for (int i = 0; i < people; i++) parent[i] = i;
        int groups = people;
        for (var pair : friends) {
            int a = root(parent, pair[0]), b = root(parent, pair[1]);
            if (a != b) { parent[a] = b; groups--; }
        }
        return groups;
    }

    private static int root(int[] parent, int person) {
        while (parent[person] != person) {
            parent[person] = parent[parent[person]];      // The next search is shorter
            person = parent[person];
        }
        return person;
    }

    /** 22. The words with the given start, by alphabet, and not more than the limit. */
    public static final class Suggestions {
        private static final class Letter {
            final TreeMap<Character, Letter> next = new TreeMap<>();
            boolean end;
        }

        private final Letter root = new Letter();

        public void add(String word) {
            Letter letter = root;
            for (char c : word.toCharArray()) letter = letter.next.computeIfAbsent(c, x -> new Letter());
            letter.end = true;
        }

        public List<String> startingWith(String start, int limit) {
            Letter letter = root;
            for (char c : start.toCharArray()) {
                letter = letter.next.get(c);
                if (letter == null) return List.of();
            }
            var result = new ArrayList<String>();
            collect(letter, new StringBuilder(start), limit, result);
            return result;
        }

        private void collect(Letter letter, StringBuilder text, int limit, List<String> result) {
            if (letter.end && result.size() < limit) result.add(text.toString());
            for (var entry : letter.next.entrySet()) {
                if (result.size() == limit) return;
                text.append(entry.getKey());
                collect(entry.getValue(), text, limit, result);
                text.setLength(text.length() - 1);
            }
        }
    }

    /** 23. The minutes of the fastest way, or -1. No road has negative minutes. */
    public static int fastestWay(int cities, List<Road> roads, int start, int goal) {
        var from = new ArrayList<List<Road>>();
        for (int i = 0; i < cities; i++) from.add(new ArrayList<>());
        for (var road : roads) from.get(road.from()).add(road);

        record Stop(int city, int minutes) {}
        int[] best = new int[cities];
        Arrays.fill(best, Integer.MAX_VALUE);
        best[start] = 0;
        var queue = new PriorityQueue<Stop>(Comparator.comparingInt(Stop::minutes));
        queue.add(new Stop(start, 0));
        while (!queue.isEmpty()) {
            Stop stop = queue.poll();
            if (stop.city() == goal) return stop.minutes();
            if (stop.minutes() > best[stop.city()]) continue;        // An old entry
            for (var road : from.get(stop.city())) {
                int minutes = stop.minutes() + road.minutes();
                if (minutes >= best[road.to()]) continue;
                best[road.to()] = minutes;
                queue.add(new Stop(road.to(), minutes));
            }
        }
        return -1;
    }

    /** 24. The longest text that is in both texts in this order, with gaps. */
    public static String longestCommon(String a, String b) {
        int[][] best = new int[a.length() + 1][b.length() + 1];    // The rests from i and from j
        for (int i = a.length() - 1; i >= 0; i--)
            for (int j = b.length() - 1; j >= 0; j--)
                best[i][j] = a.charAt(i) == b.charAt(j) ? 1 + best[i + 1][j + 1]
                    : Math.max(best[i + 1][j], best[i][j + 1]);
        var result = new StringBuilder();
        for (int i = 0, j = 0; i < a.length() && j < b.length(); )
            if (a.charAt(i) == b.charAt(j)) { result.append(a.charAt(i)); i++; j++; }
            else if (best[i + 1][j] >= best[i][j + 1]) i++;
            else j++;
        return result.toString();
    }

    /** 25. The largest number of meetings {start, end} that fit into one room. 9-10 and 10-11 fit. */
    public static int mostMeetings(int[][] meetings) {
        int[][] sorted = meetings.clone();
        Arrays.sort(sorted, Comparator.comparingInt(m -> m[1]));     // The one that ends first
        int count = 0, free = Integer.MIN_VALUE;
        for (var meeting : sorted)
            if (meeting[0] >= free) { count++; free = meeting[1]; }
        return count;
    }
}
