// java examples/ch21/Q02Pairs.java
static class Node {
    int value; Node next;
    Node(int value, Node next) { this.value = value; this.next = next; }
    @Override public String toString() { return value + (next == null ? "" : " " + next); }
}

/** 1 2 3 4 5 becomes 2 1 4 3 5. Changes the links and not the values. */
Node swapPairs(Node head) {
    Node start = new Node(0, head), before = start;
    while (before.next != null && before.next.next != null) {
        Node first = before.next, second = first.next;
        first.next = second.next;
        second.next = first;
        before.next = second;
        before = first;                                      // It is now the second one
    }
    return start.next;
}

void main() {
    IO.println(swapPairs(new Node(1, new Node(2, new Node(3, new Node(4, new Node(5, null)))))));   // => 2 1 4 3 5
    IO.println(swapPairs(new Node(1, null)));                                                        // => 1
    IO.println(swapPairs(null));                                                                     // => null
}
