int depth = 0;

void recurse() { depth++; recurse(); }

void main() {
    try {
        recurse();
    } catch (StackOverflowError e) {
        IO.println("the stack is full");           // => the stack is full
    }
    IO.println(depth > 1_000);                     // => true

    var work = new ArrayDeque<Integer>(List.of(1_000_000));
    long steps = 0;
    while (!work.isEmpty()) {                      // Your own stack, on the heap
        int n = work.pop();
        steps++;
        if (n > 1) work.push(n - 1);
    }
    IO.println(steps);                             // => 1000000
}
