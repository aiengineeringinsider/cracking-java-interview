// java examples/ch21/Q33MarkSweep.java
static class Item {
    final String name; final List<Item> links = new ArrayList<>(); boolean marked;
    Item(String name) { this.name = name; }
    @Override public String toString() { return name; }
}

final List<Item> heap = new ArrayList<>(), roots = new ArrayList<>();

Item create(String name) {
    var item = new Item(name);
    heap.add(item);
    return item;
}

void collect() {
    var open = new ArrayDeque<>(roots);                      // Mark, without recursion
    while (!open.isEmpty()) {
        var item = open.pop();
        if (item.marked) continue;
        item.marked = true;
        open.addAll(item.links);
    }
    heap.removeIf(item -> !item.marked);                     // Sweep
    heap.forEach(item -> item.marked = false);               // Ready for the next time
}

void main() {
    Item order = create("order"), customer = create("customer");
    Item a = create("a"), b = create("b");
    order.links.add(customer);
    a.links.add(b);
    b.links.add(a);                                          // A circle that nobody needs
    roots.add(order);
    collect();
    IO.println(heap);                                        // => [order, customer]
}
