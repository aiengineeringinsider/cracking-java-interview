record Range(int low, int high) {}

volatile Range range = new Range(0, 10);

void main() throws InterruptedException {
    var writer = Thread.ofPlatform().start(() -> {
        for (int i = 0; i < 2_000_000; i++) range = new Range(i, i + 10);   // One write
    });
    long reads = 0, mixed = 0;
    while (writer.isAlive()) {
        var now = range;                               // One read, then use only "now"
        if (now.high() - now.low() != 10) mixed++;
        reads++;
    }
    IO.println(reads > 0);                             // => true
    IO.println("mixed pairs: " + mixed);               // => mixed pairs: 0
}
