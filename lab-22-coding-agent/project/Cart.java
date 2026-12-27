import java.util.*;

/** All prices are in cents. */
class Cart {
    record Line(String isbn, int cents, int quantity) {}

    private final List<Line> lines = new ArrayList<>();

    void add(String isbn, int cents, int quantity) { lines.add(new Line(isbn, cents, quantity)); }

    int total() {
        int sum = 0;
        for (var line : lines) sum += line.cents();
        return sum;
    }

    /** From 50 euros, the parcel is free. */
    int parcel() { return total() > 5000 ? 0 : 390; }
}
