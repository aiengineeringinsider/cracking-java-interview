class CountingSet<E> extends HashSet<E> {
    int added = 0;
    @Override public boolean add(E e) { added++; return super.add(e); }
    @Override public boolean addAll(Collection<? extends E> all) {
        added += all.size();
        return super.addAll(all);                    // HashSet calls add for each element
    }
}

class Counter<E> {                                   // Has a set, and is not a set
    private final Set<E> set = new HashSet<>();
    int added = 0;
    void addAll(Collection<? extends E> all) { added += all.size(); set.addAll(all); }
}

void main() {
    var inherited = new CountingSet<String>();
    var composed = new Counter<String>();
    inherited.addAll(List.of("a", "b", "c"));
    composed.addAll(List.of("a", "b", "c"));
    IO.println(inherited.added + " and " + composed.added);    // => 6 and 3
}
