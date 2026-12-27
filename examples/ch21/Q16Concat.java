// java examples/ch21/Q16Concat.java
long milliseconds(Runnable work) {
    long start = System.nanoTime();
    work.run();
    return (System.nanoTime() - start) / 1_000_000;
}

void main() {
    int lines = 100_000;
    long plus = milliseconds(() -> { String text = ""; for (int i = 0; i < lines; i++) text += "one line\n"; });
    long builder = milliseconds(() -> { var text = new StringBuilder(); for (int i = 0; i < lines; i++) text.append("one line\n"); });
    IO.println("+ in a loop: " + plus + " ms, StringBuilder: " + builder + " ms");
}
