import java.lang.reflect.Proxy;

interface Orders { void save(); void saveAll(); }

class OrderService implements Orders {
    public void save() { IO.println("  save"); }
    public void saveAll() { save(); save(); }        // Calls itself, not the proxy
}

Orders transactional(Orders target, String method) {
    return (Orders) Proxy.newProxyInstance(Orders.class.getClassLoader(),
        new Class<?>[] {Orders.class}, (_, called, args) -> {
            if (!called.getName().equals(method)) return called.invoke(target, args);
            IO.println("begin");
            var result = called.invoke(target, args);
            IO.println("commit");
            return result;
        });
}

void main() {
    var orders = transactional(new OrderService(), "save");
    orders.save();
    // => begin
    // => save
    // => commit
    orders.saveAll();
    // => save
    // => save
}
