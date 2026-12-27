// java examples/ch21/Q12Anagrams.java
/** All places where an anagram of the word begins. */
List<Integer> anagrams(String text, String word) {
    int[] missing = new int[128];                            // Letters that we still need
    word.chars().forEach(c -> missing[c]++);
    int open = word.length();
    var places = new ArrayList<Integer>();
    for (int right = 0; right < text.length(); right++) {
        if (missing[text.charAt(right)]-- > 0) open--;
        int left = right - word.length();                    // This letter leaves the window
        if (left >= 0 && ++missing[text.charAt(left)] > 0) open++;
        if (open == 0) places.add(left + 1);
    }
    return places;
}

void main() {
    IO.println(anagrams("cbaebabacd", "abc") + " " + anagrams("abab", "ab"));     // => [0, 6] [0, 1, 2]
}
