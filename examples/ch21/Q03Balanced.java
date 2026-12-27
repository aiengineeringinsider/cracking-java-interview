// java examples/ch21/Q03Balanced.java
/** A star is "(", ")", or nothing. low and high are the possible numbers of open brackets. */
boolean balanced(String text) {
    int low = 0, high = 0;
    for (char c : text.toCharArray()) {
        low += c == '(' ? 1 : -1;
        high += c == ')' ? -1 : 1;
        if (high < 0) return false;                          // Too many ")"
        low = Math.max(low, 0);
    }
    return low == 0;
}

/** Tries each meaning of each star. Slow, but surely correct. */
boolean slow(String text, int i, int open) {
    if (open < 0) return false;
    if (i == text.length()) return open == 0;
    char c = text.charAt(i);
    return c != ')' && slow(text, i + 1, open + 1) || c != '(' && slow(text, i + 1, open - 1)
        || c == '*' && slow(text, i + 1, open);
}

void main() {
    IO.println(balanced("(*))") + " " + balanced("(()") + " " + balanced(")("));   // => true false false
    var random = new Random(42);
    boolean same = true;
    for (int i = 0; i < 20_000; i++) {
        String text = random.ints(random.nextInt(9), 0, 3).mapToObj(n -> "()*".substring(n, n + 1))
            .collect(Collectors.joining());
        same &= balanced(text) == slow(text, 0, 0);
    }
    IO.println(same);                                        // => true
}
