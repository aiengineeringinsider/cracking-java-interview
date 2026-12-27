void reverse(String[] words) {
    for (int left = 0, right = words.length - 1; left < right; left++, right--) {
        String word = words[left];
        words[left] = words[right];
        words[right] = word;
    }
}

/** For one text: whole characters, not single chars. */
String reverse(String text) {
    int[] points = text.codePoints().toArray();
    var result = new StringBuilder();
    for (int i = points.length - 1; i >= 0; i--) result.appendCodePoint(points[i]);
    return result.toString();
}

void main() {
    for (var words : new String[][] {{}, {"a"}, {"a", "b"}, {"a", "b", "c"}}) {
        reverse(words);
        IO.println(Arrays.toString(words));
    }
    // => []
    // => [a]
    // => [b, a]
    // => [c, b, a]
    // An emoji has two chars, and it must stay whole
    IO.println(reverse("a\uD83D\uDE00").equals("\uD83D\uDE00a"));  // => true
}
