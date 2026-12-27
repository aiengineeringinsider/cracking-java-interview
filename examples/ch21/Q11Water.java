// java examples/ch21/Q11Water.java
/** Water above a wall depends only on the lower one of the highest walls at both sides. */
int water(int[] walls) {
    int left = 0, right = walls.length - 1, highLeft = 0, highRight = 0, water = 0;
    while (left < right) {
        if (walls[left] < walls[right]) {
            highLeft = Math.max(highLeft, walls[left]);
            water += highLeft - walls[left++];
        } else {
            highRight = Math.max(highRight, walls[right]);
            water += highRight - walls[right--];
        }
    }
    return water;
}

/** For each place, looks at all walls to the left and to the right. */
int slow(int[] walls) {
    return IntStream.range(0, walls.length).map(i -> Math.min(
        Arrays.stream(walls, 0, i + 1).max().orElse(0),
        Arrays.stream(walls, i, walls.length).max().orElse(0)) - walls[i]).sum();
}

void main() {
    IO.println(water(new int[] {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}));      // => 6
    var random = new Random(42);
    IO.println(IntStream.range(0, 20_000).allMatch(n -> {
        int[] walls = random.ints(random.nextInt(12), 0, 8).toArray();
        return water(walls) == slow(walls);
    }));                                                     // => true
}
