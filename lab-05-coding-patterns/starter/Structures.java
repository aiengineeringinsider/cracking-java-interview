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
        throw new UnsupportedOperationException("TODO: isSearchTree");
    }

    /** 12. The values of the tree, level by level. */
    public static List<List<Integer>> levels(Tree tree) {
        throw new UnsupportedOperationException("TODO: levels");
    }

    /** 13. The number of groups of '#' cells that touch at a side. */
    public static int islands(String... rows) {
        throw new UnsupportedOperationException("TODO: islands");
    }

    /** 14. An order for the tasks, where {a, b} means a before b. Empty if there is a cycle. */
    public static List<Integer> taskOrder(int tasks, int[][] before) {
        throw new UnsupportedOperationException("TODO: taskOrder");
    }

    /** 15. The smallest number of coins for the amount, or -1. */
    public static int fewestCoins(int[] coins, int amount) {
        throw new UnsupportedOperationException("TODO: fewestCoins");
    }
}
