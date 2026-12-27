package lab05;

import java.util.*;

/** Trees, graphs, and dynamic programming. */
public final class Structures {
    public record Tree(int value, Tree left, Tree right) {
        public Tree(int value) { this(value, null, null); }
    }

    private Structures() {}

    /** 11. True if the tree is a correct binary search tree with no equal values. */
    public static boolean isSearchTree(Tree tree) {
        return isBetween(tree, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean isBetween(Tree t, long low, long high) {
        return t == null || low < t.value() && t.value() < high
            && isBetween(t.left(), low, t.value()) && isBetween(t.right(), t.value(), high);
    }

    /** 12. The values of the tree, level by level. */
    public static List<List<Integer>> levels(Tree tree) {
        var levels = new ArrayList<List<Integer>>();
        var queue = new ArrayDeque<Tree>();
        if (tree != null) queue.add(tree);
        while (!queue.isEmpty()) {
            var level = new ArrayList<Integer>();
            for (int left = queue.size(); left > 0; left--) {   // Only this level
                var t = queue.poll();
                level.add(t.value());
                if (t.left() != null) queue.add(t.left());
                if (t.right() != null) queue.add(t.right());
            }
            levels.add(level);
        }
        return levels;
    }

    /** 13. The number of groups of '#' cells that touch at a side. */
    public static int islands(String... rows) {
        var seen = new HashSet<List<Integer>>();
        int count = 0;
        for (int r = 0; r < rows.length; r++)
            for (int c = 0; c < rows[r].length(); c++)
                if (rows[r].charAt(c) == '#' && seen.add(List.of(r, c))) {
                    count++;
                    visit(rows, r, c, seen);
                }
        return count;
    }

    private static void visit(String[] rows, int row, int column, Set<List<Integer>> seen) {
        var queue = new ArrayDeque<int[]>(List.of(new int[] {row, column}));
        while (!queue.isEmpty()) {
            var cell = queue.poll();
            for (var step : new int[][] {{0, 1}, {1, 0}, {0, -1}, {-1, 0}}) {
                int r = cell[0] + step[0], c = cell[1] + step[1];
                boolean inside = r >= 0 && r < rows.length && c >= 0 && c < rows[r].length();
                if (inside && rows[r].charAt(c) == '#' && seen.add(List.of(r, c)))
                    queue.add(new int[] {r, c});
            }
        }
    }

    /** 14. An order for the tasks, where {a, b} means a before b. Empty if there is a cycle. */
    public static List<Integer> taskOrder(int tasks, int[][] before) {
        var next = new ArrayList<List<Integer>>();
        for (int i = 0; i < tasks; i++) next.add(new ArrayList<>());
        var waitsFor = new int[tasks];
        for (var pair : before) { next.get(pair[0]).add(pair[1]); waitsFor[pair[1]]++; }

        var ready = new ArrayDeque<Integer>();
        for (int i = 0; i < tasks; i++) if (waitsFor[i] == 0) ready.add(i);
        var order = new ArrayList<Integer>();
        while (!ready.isEmpty()) {
            int task = ready.poll();
            order.add(task);
            for (int n : next.get(task)) if (--waitsFor[n] == 0) ready.add(n);
        }
        return order.size() == tasks ? order : List.of();
    }

    /** 15. The smallest number of coins for the amount, or -1. */
    public static int fewestCoins(int[] coins, int amount) {
        var best = new int[amount + 1];
        Arrays.fill(best, amount + 1);                    // More than any real answer
        best[0] = 0;
        for (int sum = 1; sum <= amount; sum++)
            for (int coin : coins)
                if (coin <= sum) best[sum] = Math.min(best[sum], best[sum - coin] + 1);
        return best[amount] > amount ? -1 : best[amount];
    }
}
