// java examples/ch20/ShortCodes.java
static final String LETTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
static final BigInteger CODES = BigInteger.valueOf(62).pow(7);        // 3.5 trillion
static final BigInteger STEP = BigInteger.valueOf(2_718_281_828_459L); // No factor 2 or 31

/** Different numbers always give different codes, and neighbors do not look like neighbors. */
String code(long id) {
    long n = BigInteger.valueOf(id).multiply(STEP).mod(CODES).longValueExact();
    var code = new char[7];
    for (int i = 6; i >= 0; i--, n /= 62) code[i] = LETTERS.charAt((int) (n % 62));
    return new String(code);
}

long id(String code) {
    long n = 0;
    for (char c : code.toCharArray()) n = n * 62 + LETTERS.indexOf(c);
    return BigInteger.valueOf(n).multiply(STEP.modInverse(CODES)).mod(CODES).longValueExact();
}

void main() {
    for (long id : new long[] {1, 2, 3, 12_000_000_000L})
        IO.println(code(id) + " " + id(code(id)));
    long different = LongStream.rangeClosed(1, 1_000_000).mapToObj(this::code).distinct().count();
    IO.println(different + " different codes for a million links");
}
// => lr7pWzj 1
// => XiFf3zS 2
// => JZNUazB 3
// => F1lyyxM 12000000000
// => 1000000 different codes for a million links
