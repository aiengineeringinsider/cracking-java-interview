package lab02;

public final class Checkout {
    private Checkout() {}

    /** Card 1.5 percent, foreign card 3.5, wallet 2, bank transfer 0. */
    public static Money fee(Payment payment) {
        throw new UnsupportedOperationException("TODO: fee, with one switch and no default");
    }

    public static String message(Outcome outcome) {
        throw new UnsupportedOperationException("TODO: message, with one switch and no default");
    }
}
