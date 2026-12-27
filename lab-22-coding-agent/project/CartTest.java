void main() {
    var cart = new Cart();
    cart.add("9780441172719", 1000, 3);
    check("three copies cost 3000 cents", 3000, cart.total());
    cart.add("9780553293357", 2000, 1);
    check("the parcel is free from 5000 cents", 0, cart.parcel());
    IO.println("2 tests pass");
}

void check(String name, int expected, int actual) {
    if (expected != actual) {
        IO.println(name + ": expected " + expected + ", but was " + actual);
        System.exit(1);
    }
}
