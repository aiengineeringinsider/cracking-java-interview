void main() {
    int[][] jobs = {{2, 5}, {1, 9}, {2, 1}};
    Arrays.sort(jobs, Comparator.<int[]>comparingInt(j -> j[0])
        .thenComparingInt(j -> j[1]));
    IO.println(Arrays.deepToString(jobs));          // => [[1, 9], [2, 1], [2, 5]]

    var letters = new int[26];                      // Faster than a map for a to z
    for (char ch : "banana".toCharArray()) letters[ch - 'a']++;
    IO.println(letters['a' - 'a'] + " " + letters['n' - 'a']);   // => 3 2
}
