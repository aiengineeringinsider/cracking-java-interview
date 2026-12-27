void change(StringBuilder text, int number) {
    text.append(" world");            // Same object: the caller sees it
    text = new StringBuilder("new");  // Only the local copy points here
    number = 99;                      // Only the local copy changes
}

void main() {
    var text = new StringBuilder("hello");
    int number = 1;
    change(text, number);
    IO.println(text + ", " + number);   // => hello world, 1
}
