// java examples/ch21/Q05Distance.java
/** The smallest distance between two different words, or -1. */
int distance(String[] words, String a, String b) {
    int lastA = -1, lastB = -1, best = Integer.MAX_VALUE;
    for (int i = 0; i < words.length; i++) {
        if (words[i].equals(a)) lastA = i;
        else if (words[i].equals(b)) lastB = i;
        else continue;
        if (lastA >= 0 && lastB >= 0) best = Math.min(best, Math.abs(lastA - lastB));
    }
    return best == Integer.MAX_VALUE ? -1 : best;
}

void main() {
    String[] words = "the quick brown fox jumps over the lazy dog and the fox sleeps".split(" ");
    IO.println(distance(words, "fox", "dog"));               // => 3
    IO.println(distance(words, "the", "fox"));               // => 1
    IO.println(distance(words, "the", "cat"));               // => -1
}
