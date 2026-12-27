package lab02;

/** All methods of payment. TODO: make sure that no other file can add one. */
public interface Payment {
    Money total();

    record Card(Money total, String lastFour, boolean foreign) implements Payment {}
    record BankTransfer(Money total, String iban) implements Payment {}
    record Wallet(Money total, String provider) implements Payment {}
}
