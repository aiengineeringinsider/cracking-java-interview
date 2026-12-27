void main() {
    int low = 1_500_000_000, high = 2_000_000_000;
    IO.println((low + high) / 2);              // => -397483648
    IO.println(low + (high - low) / 2);        // => 1750000000

    Comparator<Integer> wrong = (a, b) -> a - b;
    IO.println(wrong.compare(Integer.MIN_VALUE, 1) < 0);        // => false
    IO.println(Integer.compare(Integer.MIN_VALUE, 1) < 0);      // => true

    IO.println(Math.abs(Integer.MIN_VALUE));   // => -2147483648
    IO.println(-7 % 3);                        // => -1
    IO.println(Math.floorMod(-7, 3));          // => 2
    IO.println('a' + 1);                       // => 98
    IO.println((char) ('a' + 1));              // => b
}
