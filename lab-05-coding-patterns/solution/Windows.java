package lab05;

import java.util.*;

/** Pointers, windows, and running sums: one pass over the data. */
public final class Windows {
    private Windows() {}

    /** 1. The indexes of two numbers in a sorted array with the given sum, or an empty array. */
    public static int[] pairWithSum(int[] sorted, int sum) {
        int left = 0, right = sorted.length - 1;
        while (left < right) {
            long now = (long) sorted[left] + sorted[right];
            if (now == sum) return new int[] {left, right};
            if (now < sum) left++; else right--;
        }
        return new int[0];
    }

    /** 2. The length of the longest part of the text with no repeated character. */
    public static int longestUnique(String text) {
        var last = new HashMap<Character, Integer>();     // Character -> last index
        int start = 0, best = 0;
        for (int end = 0; end < text.length(); end++) {
            Integer before = last.put(text.charAt(end), end);
            if (before != null) start = Math.max(start, before + 1);
            best = Math.max(best, end - start + 1);
        }
        return best;
    }

    /** 3. The shortest part of the text that contains all characters of need, or "". */
    public static String shortestCover(String text, String need) {
        if (need.isEmpty()) return "";
        var missing = new HashMap<Character, Integer>();  // Below 0: more than necessary
        for (char c : need.toCharArray()) missing.merge(c, 1, Integer::sum);
        int open = need.length(), start = 0, bestStart = 0, best = Integer.MAX_VALUE;
        for (int end = 0; end < text.length(); end++) {
            if (missing.merge(text.charAt(end), -1, Integer::sum) >= 0) open--;
            while (open == 0) {
                if (end - start + 1 < best) { best = end - start + 1; bestStart = start; }
                if (missing.merge(text.charAt(start++), 1, Integer::sum) > 0) open++;
            }
        }
        return best == Integer.MAX_VALUE ? "" : text.substring(bestStart, bestStart + best);
    }

    /** 4. How many parts of the array have the given sum. Negative numbers are permitted. */
    public static int partsWithSum(int[] numbers, int sum) {
        var seen = new HashMap<Long, Integer>(Map.of(0L, 1));   // Running sum -> how often
        long running = 0;
        int count = 0;
        for (int n : numbers) {
            running += n;
            count += seen.getOrDefault(running - sum, 0);
            seen.merge(running, 1, Integer::sum);
        }
        return count;
    }

    /** 5. For each day, the number of days until a warmer day, or 0. */
    public static int[] daysUntilWarmer(int[] degrees) {
        var days = new int[degrees.length];
        var waiting = new ArrayDeque<Integer>();          // Days with no answer, coldest on top
        for (int day = 0; day < degrees.length; day++) {
            while (!waiting.isEmpty() && degrees[waiting.peek()] < degrees[day]) {
                int earlier = waiting.pop();
                days[earlier] = day - earlier;
            }
            waiting.push(day);
        }
        return days;
    }
}
