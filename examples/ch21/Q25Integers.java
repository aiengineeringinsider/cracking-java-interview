// java examples/ch21/Q25Integers.java
void main() {
    Integer a = 127, b = 127, c = 128, d = 128;
    IO.println((a == b) + " " + (c == d) + " " + c.equals(d));      // => true false true

    var numbers = new ArrayList<>(List.of(10, 20, 30));
    numbers.remove(1);                                       // The index
    numbers.remove(Integer.valueOf(10));                     // The value
    IO.println(numbers);                                     // => [30]

    Integer stock = null;
    try { int n = stock; } catch (NullPointerException e) { IO.println("null"); }   // => null
}
