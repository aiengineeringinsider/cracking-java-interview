long calls;

long simple(int n) {
    calls++;
    return n < 2 ? n : simple(n - 1) + simple(n - 2);
}

long loop(int n) {
    long before = 1, now = 0;
    for (int i = 0; i < n; i++) {
        long next = Math.addExact(before, now);         // An error, not a wrong number
        before = now;
        now = next;
    }
    return now;
}

void main() {
    IO.println(simple(30) + " after " + calls + " calls"); // => 832040 after 2692537 calls
    IO.println(loop(30) + " after 30 steps");              // => 832040 after 30 steps
    IO.println(loop(0) + ", " + loop(1));                  // => 0, 1
    IO.println(loop(92));                                  // => 7540113804746346429
    try { loop(93); } catch (ArithmeticException e) { IO.println(e.getMessage()); } // => long overflow
}
