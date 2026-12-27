record OrderPlaced(String id, long cents) {}

class Events {
    private final Map<Class<?>, List<Consumer<Object>>> listeners = new LinkedHashMap<>();
    <E> void on(Class<E> type, Consumer<E> listener) {
        listeners.computeIfAbsent(type, _ -> new ArrayList<>())
            .add(event -> listener.accept(type.cast(event)));
    }
    void publish(Object event) {
        listeners.getOrDefault(event.getClass(), List.of())
            .forEach(listener -> listener.accept(event));
    }
}

void main() {
    var events = new Events();
    events.on(OrderPlaced.class, order -> IO.println("mail for " + order.id()));
    events.on(OrderPlaced.class, order -> IO.println("points: " + order.cents() / 100));
    events.publish(new OrderPlaced("o-1", 2_500));   // The order code knows no listener
    // => mail for o-1
    // => points: 25
}
