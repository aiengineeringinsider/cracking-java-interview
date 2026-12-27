// java examples/ch21/Q29Tree.java
record Point(int x, int y) {}

void main() {
    var set = new TreeSet<Object>();
    set.add(1);
    try { set.add("two"); } catch (ClassCastException e) { IO.println("mixed"); }   // => mixed
    try { new TreeSet<>().add(new Point(1, 2)); }
    catch (ClassCastException e) { IO.println("not Comparable"); }   // => not Comparable
    var points = new TreeSet<>(Comparator.comparingInt(Point::x));
    points.add(new Point(1, 2));
    points.add(new Point(1, 9));
    IO.println(points);                                      // => [Point[x=1, y=2]]
}
