void main() {
    var queue = new ArrayDeque<Integer>();          // First in, first out
    queue.offer(1); queue.offer(2);
    IO.println(queue.poll());                       // => 1
    var stack = new ArrayDeque<Integer>();          // Last in, first out
    stack.push(1); stack.push(2);
    IO.println(stack.pop());                        // => 2
    var heap = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));
    heap.add(new int[] {7, 30}); heap.add(new int[] {8, 10});
    IO.println(heap.peek()[0]);                     // => 8
}
