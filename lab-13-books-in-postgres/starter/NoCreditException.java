package lab13;

/** A checked exception: the caller must decide what to tell the customer. */
public class NoCreditException extends Exception {
    public NoCreditException(String customer) { super("not enough credit: " + customer); }
}
