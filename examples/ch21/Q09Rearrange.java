// java examples/ch21/Q09Rearrange.java
/** No two neighbors are equal, or the text is empty if this is not possible. */
String rearrange(String text) {
    var counts = new TreeMap<Character, Integer>();
    for (char c : text.toCharArray()) counts.merge(c, 1, Integer::sum);
    var letters = new ArrayList<>(counts.keySet());
    letters.sort(Comparator.comparing(counts::get, Comparator.reverseOrder()));
    if (text.isEmpty() || counts.get(letters.getFirst()) > (text.length() + 1) / 2) return "";

    var result = new char[text.length()];
    int i = 0;                                               // First 0, 2, 4, and then 1, 3, 5
    for (char c : letters)
        for (int n = counts.get(c); n > 0; n--) {
            result[i] = c;
            i = i + 2 < result.length ? i + 2 : 1;
        }
    return new String(result);
}

void main() {
    IO.println(rearrange("aab") + " " + rearrange("aaabbc") + " '" + rearrange("aaab") + "'");   // => aba ababac ''
    var random = new Random(42);
    boolean good = true;
    for (int round = 0; round < 50_000; round++) {
        String text = random.ints(1 + random.nextInt(8), 'a', 'd').mapToObj(c -> "" + (char) c)
            .collect(Collectors.joining());
        String result = rearrange(text);
        long most = text.chars().mapToLong(c -> text.chars().filter(d -> d == c).count()).max().orElse(0);
        good &= result.isEmpty() == (most > (text.length() + 1) / 2);
        good &= IntStream.range(1, result.length()).noneMatch(k -> result.charAt(k) == result.charAt(k - 1));
        good &= result.isEmpty() || Arrays.equals(text.chars().sorted().toArray(), result.chars().sorted().toArray());
    }
    IO.println(good);                                        // => true
}
