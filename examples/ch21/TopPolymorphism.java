// java examples/ch21/TopPolymorphism.java
interface Payment { long fee(long cents); }
record Card() implements Payment { public long fee(long cents) { return cents * 15 / 1_000; } }
record Transfer() implements Payment { public long fee(long cents) { return 0; } }

String kind(Payment p) { return "some payment"; }          // Overload: the compiler selects
String kind(Card c) { return "a card"; }

void main() {
    for (Payment p : List.of(new Card(), new Transfer()))
        IO.println(kind(p) + ", fee " + p.fee(10_000));
    // => some payment, fee 150
    // => some payment, fee 0
}
