void main() {
    int version = Runtime.version().feature();
    IO.println("Java 25 or later: " + (version >= 25));   // => Java 25 or later: true
}
