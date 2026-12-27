void main() {
    var steps = new ArrayList<String>();
    var pipeline = Stream.of(3, 8, 12, 20)
        .filter(n -> { steps.add("filter " + n); return n > 5; })
        .map(n -> { steps.add("map " + n); return n * 10; });
    IO.println(steps);                     // => []
    IO.println(pipeline.findFirst().get());   // => 80
    IO.println(steps);                     // => [filter 3, filter 8, map 8]
    try {
        pipeline.count();
    } catch (IllegalStateException e) {
        IO.println("a stream works one time");   // => a stream works one time
    }
}
