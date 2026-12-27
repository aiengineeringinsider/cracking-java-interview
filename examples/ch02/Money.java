void main() {
    IO.println(0.1 + 0.2);                          // => 0.30000000000000004
    IO.println(new BigDecimal(0.1).scale());        // => 55
    var a = new BigDecimal("2.0");
    var b = new BigDecimal("2.00");
    IO.println(a.equals(b));                        // => false
    IO.println(a.compareTo(b) == 0);                // => true
    IO.println(new HashSet<>(List.of(a, b)).size());   // => 2
    IO.println(new TreeSet<>(List.of(a, b)).size());   // => 1
    var third = BigDecimal.TEN.divide(new BigDecimal("3"), 2, RoundingMode.HALF_EVEN);
    IO.println(third);                              // => 3.33
}
