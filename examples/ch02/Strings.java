void main() {
    String name = "java";
    name.toUpperCase();                          // The result is lost
    IO.println(name);                            // => java
    name = name.toUpperCase();                   // A new object
    IO.println(name);                            // => JAVA

    var text = new StringBuilder();              // One object that grows
    for (int i = 1; i <= 3; i++) text.append(i).append(' ');
    IO.println(text.toString().strip());         // => 1 2 3

    IO.println("a,b,,".split(",").length);       // => 2
    IO.println("a,b,,".split(",", -1).length);   // => 4
}
