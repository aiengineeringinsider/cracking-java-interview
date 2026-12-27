package lab16;

class NoPriceException extends RuntimeException {
    NoPriceException(String isbn, Throwable cause) { super("No price for " + isbn, cause); }
}
