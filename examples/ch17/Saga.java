// java examples/ch17/Saga.java
record Step(String name, Runnable work, Runnable undo) {}

void run(List<Step> steps) {
    var done = new ArrayDeque<Step>();
    for (var step : steps)
        try {
            step.work().run();
            done.push(step);
        } catch (RuntimeException e) {
            IO.println(step.name() + " failed: " + e.getMessage());
            while (!done.isEmpty()) done.pop().undo().run();      // The last step first
            return;
        }
    IO.println("The order is complete");
}

void main() {
    run(List.of(
        new Step("Stock", () -> IO.println("Keep one copy"), () -> IO.println("Free the copy")),
        new Step("Payment", () -> IO.println("Charge 9 euros"), () -> IO.println("Refund 9 euros")),
        new Step("Parcel", () -> { throw new IllegalStateException("no driver"); }, () -> {})));
}
// => Keep one copy
// => Charge 9 euros
// => Parcel failed: no driver
// => Refund 9 euros
// => Free the copy
