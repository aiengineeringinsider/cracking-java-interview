// The attention of one word, reduced to its core: a softmax over scores.
double[] softmax(double[] scores) {
    double[] shares = Arrays.stream(scores).map(Math::exp).toArray();
    double sum = Arrays.stream(shares).sum();
    return Arrays.stream(shares).map(s -> s / sum).toArray();
}

void main() {
    // One word has the score 8. All other words have the score 1.
    for (int words : List.of(10, 1_000, 10_000, 100_000)) {
        double[] scores = new double[words];
        Arrays.fill(scores, 1);
        scores[0] = 8;
        IO.println("%,d words: %.1f%%".formatted(words, 100 * softmax(scores)[0]));
    }
    // => 10 words: 99.2%
    // => 1,000 words: 52.3%
    // => 10,000 words: 9.9%
    // => 100,000 words: 1.1%
}
