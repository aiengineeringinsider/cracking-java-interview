// java examples/ch21/Q10Exit.java
/** The fewest steps to a "0" at the border. "+" is a wall. Returns -1 if there is no way. */
int exit(String[] grid, int row, int column) {
    var seen = new boolean[grid.length][grid[0].length()];
    var queue = new ArrayDeque<int[]>(List.of(new int[] {row, column, 0}));
    seen[row][column] = true;
    while (!queue.isEmpty()) {
        int[] here = queue.poll();
        int r = here[0], c = here[1];
        if (r == 0 || c == 0 || r == seen.length - 1 || c == seen[0].length - 1) return here[2];
        for (int[] next : new int[][] {{r + 1, c}, {r - 1, c}, {r, c + 1}, {r, c - 1}}) {
            if (seen[next[0]][next[1]] || grid[next[0]].charAt(next[1]) == '+') continue;
            seen[next[0]][next[1]] = true;                   // Now, and not when you take it out
            queue.add(new int[] {next[0], next[1], here[2] + 1});
        }
    }
    return -1;
}

void main() {
    String[] grid = {"+++++",
                     "+000+",
                     "+0+0+",
                     "+0+00",
                     "+++++"};
    IO.println(exit(grid, 3, 1));                            // => 7
    IO.println(exit(new String[] {"+++", "+0+", "+++"}, 1, 1));    // => -1
}
