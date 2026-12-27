void main() {
    Integer a = 127, b = 127, c = 1000, d = 1000;
    IO.println(a == b);                    // => true
    IO.println(c == d);                    // => false
    IO.println(c.equals(d));               // => true

    String one = "java";
    String two = new String("java");
    IO.println(one == two);                // => false
    IO.println(one == two.intern());       // => true
    IO.println(one.equals(two));           // => true
}
