// java examples/ch21/Q26Lazy.java
void main() {
    var stream = Stream.of("dune", "emma", "it")
        .filter(title -> { IO.println("filter " + title); return title.length() == 4; })
        .map(title -> { IO.println("map " + title); return title.toUpperCase(); });
    IO.println("nothing yet");                               // => nothing yet
    IO.println(stream.findFirst().orElseThrow());
    // => filter dune
    // => map dune
    // => DUNE
    try { stream.count(); } catch (IllegalStateException e) { IO.println("used"); }   // => used
}
