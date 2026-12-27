package lab05;

import java.util.*;

/** Binary search, heaps, and sorting. */
public final class Searching {
    private Searching() {}

    /** 6. The first index with a value of at least target, or the length of the array. */
    public static int firstAtLeast(int[] sorted, int target) {
        int low = 0, high = sorted.length;                // The answer is in low..high
        while (low < high) {
            int middle = low + (high - low) / 2;
            if (sorted[middle] >= target) high = middle; else low = middle + 1;
        }
        return low;
    }

    /** 7. The smallest truck that moves the boxes, in this order, in the given days. */
    public static int smallestTruck(int[] boxes, int days) {
        int low = 0, high = 0;
        for (int box : boxes) { low = Math.max(low, box); high += box; }
        while (low < high) {
            int size = low + (high - low) / 2;
            if (daysNeeded(boxes, size) <= days) high = size; else low = size + 1;
        }
        return low;
    }

    private static int daysNeeded(int[] boxes, int size) {
        int days = 1, load = 0;
        for (int box : boxes) {
            if (load + box > size) { days++; load = 0; }
            load += box;
        }
        return days;
    }

    /** 8. The k most frequent words, the most frequent first. Equal counts: by alphabet. */
    public static List<String> topWords(List<String> words, int k) {
        var count = new HashMap<String, Integer>();
        for (var word : words) count.merge(word, 1, Integer::sum);
        Comparator<String> best = Comparator.<String>comparingInt(count::get).reversed()
            .thenComparing(Comparator.naturalOrder());
        var heap = new PriorityQueue<>(best.reversed());  // The worst of the best k is on top
        for (var word : count.keySet()) {
            heap.add(word);
            if (heap.size() > k) heap.poll();
        }
        return heap.stream().sorted(best).toList();
    }

    /** 9. One sorted list from many sorted lists. */
    public static List<Integer> mergeAll(List<List<Integer>> lists) {
        record Head(int value, Iterator<Integer> rest) {}
        var heap = new PriorityQueue<Head>(Comparator.comparingInt(Head::value));
        for (var list : lists) {
            var rest = list.iterator();
            if (rest.hasNext()) heap.add(new Head(rest.next(), rest));
        }
        var merged = new ArrayList<Integer>();
        while (!heap.isEmpty()) {
            var head = heap.poll();
            merged.add(head.value());
            if (head.rest().hasNext()) heap.add(new Head(head.rest().next(), head.rest()));
        }
        return merged;
    }

    /** 10. Joins meetings that touch or overlap. The input does not change. */
    public static List<int[]> joinMeetings(int[][] meetings) {
        var sorted = meetings.clone();
        Arrays.sort(sorted, Comparator.comparingInt(m -> m[0]));
        var joined = new ArrayList<int[]>();
        for (var m : sorted) {
            if (!joined.isEmpty() && m[0] <= joined.getLast()[1])
                joined.getLast()[1] = Math.max(joined.getLast()[1], m[1]);
            else joined.add(m.clone());
        }
        return joined;
    }
}
