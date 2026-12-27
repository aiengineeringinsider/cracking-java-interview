class Shape { String name() { return "shape"; } }
class Circle extends Shape { @Override String name() { return "circle"; } }

String describe(Shape s) { return "a shape"; }
String describe(Circle c) { return "a circle"; }

void main() {
    Shape s = new Circle();
    IO.println(s.name());              // => circle
    IO.println(describe(s));           // => a shape
    IO.println(describe((Circle) s));  // => a circle
}
