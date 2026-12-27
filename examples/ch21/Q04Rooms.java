// java examples/ch21/Q04Rooms.java
/** The largest number of meetings at the same time. A room is free at the end of a meeting. */
int rooms(int[][] meetings) {
    int[] starts = Arrays.stream(meetings).mapToInt(m -> m[0]).sorted().toArray();
    int[] ends = Arrays.stream(meetings).mapToInt(m -> m[1]).sorted().toArray();
    int most = 0;
    for (int start = 0, end = 0; start < starts.length; start++) {
        while (ends[end] <= starts[start]) end++;            // These meetings are over
        most = Math.max(most, start - end + 1);
    }
    return most;
}

void main() {
    IO.println(rooms(new int[][] {{0, 30}, {5, 10}, {15, 20}}));      // => 2
    IO.println(rooms(new int[][] {{5, 10}, {10, 15}}));               // => 1
    IO.println(rooms(new int[0][]));                                  // => 0
}
