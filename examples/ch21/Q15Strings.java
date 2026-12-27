// java examples/ch21/Q15Strings.java
void main() {
    String a = "java", b = "java", c = new String("java"), d = "ja" + "va";
    IO.println(a == b);                                      // => true
    IO.println(a == d);                                      // => true
    IO.println(a == c);                                      // => false
    IO.println(a == c.intern());                             // => true
    IO.println(a.equals(c));                                 // => true
}
