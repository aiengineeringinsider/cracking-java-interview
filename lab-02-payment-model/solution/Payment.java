package lab02;

/** All methods of payment. No other file can add one. */
public sealed interface Payment {
    Money total();

    record Card(Money total, String lastFour, boolean foreign) implements Payment {
        public Card {
            if (!lastFour.matches("\\d{4}"))
                throw new IllegalArgumentException("lastFour needs 4 digits");
        }
    }
    record BankTransfer(Money total, String iban) implements Payment {}
    record Wallet(Money total, String provider) implements Payment {}
}
