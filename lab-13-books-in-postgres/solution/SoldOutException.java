package lab13;

public class SoldOutException extends RuntimeException {
    public SoldOutException(String isbn) { super("not enough copies of " + isbn); }
}
