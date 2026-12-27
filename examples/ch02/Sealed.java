sealed interface Delivery permits Courier, Pickup, Email {}
record Courier(String city, double kg) implements Delivery {}
record Pickup(String shop) implements Delivery {}
record Email(String address) implements Delivery {}

int cents(Delivery d) {
    return switch (d) {
        case Courier(var city, var kg) when kg > 20 -> 2500;
        case Courier c -> 900;
        case Pickup _, Email _ -> 0;       // No default: the compiler checks all
    };
}

void main() {
    IO.println(cents(new Courier("Oslo", 25)));    // => 2500
    IO.println(cents(new Courier("Oslo", 2)));     // => 900
    IO.println(cents(new Email("a@example.com")));   // => 0
}
