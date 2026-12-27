package lab02;

/** The result of a payment. A failure that you expect is a value, not an exception. */
public sealed interface Outcome {
    record Approved(String id) implements Outcome {}
    record Declined(String reason, boolean retry) implements Outcome {}
    record Pending(String id, int hours) implements Outcome {}
}
