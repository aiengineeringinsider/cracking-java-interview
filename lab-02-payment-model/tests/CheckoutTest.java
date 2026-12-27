package lab02;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import lab02.Outcome.*;
import lab02.Payment.*;
import org.junit.jupiter.api.Test;

class CheckoutTest {
    private static Money eur(String amount) { return Money.of(amount, "EUR"); }

    @Test void equalAmountsAreEqualObjects() {
        assertEquals(eur("2.0"), eur("2.00"));
        assertEquals(eur("2").hashCode(), eur("2.00").hashCode());
        assertEquals("2.00 EUR", eur("2").toString());
    }

    @Test void eachCurrencyHasItsOwnScale() {
        assertEquals("500 JPY", Money.of("500", "JPY").toString());
        assertThrows(ArithmeticException.class, () -> Money.of("500.5", "JPY"));
        assertThrows(ArithmeticException.class, () -> eur("1.005"));
    }

    @Test void addsOnlyTheSameCurrency() {
        assertEquals(eur("0.30"), eur("0.10").plus(eur("0.20")));
        assertThrows(IllegalArgumentException.class, () -> eur("1").plus(Money.of("1", "USD")));
    }

    @Test void roundsHalfToEven() {
        assertEquals(eur("0.02"), eur("1.00").percent("2.5"));   // 0.025
        assertEquals(eur("0.04"), eur("1.00").percent("3.5"));   // 0.035
    }

    @Test void eachMethodHasItsFee() {
        assertEquals(eur("1.50"), Checkout.fee(new Card(eur("100"), "4242", false)));
        assertEquals(eur("3.50"), Checkout.fee(new Card(eur("100"), "4242", true)));
        assertEquals(eur("2.00"), Checkout.fee(new Wallet(eur("100"), "Pay")));
        assertEquals(eur("0.00"), Checkout.fee(new BankTransfer(eur("100"), "NO93")));
    }

    @Test void theListOfMethodsIsClosed() {
        assertTrue(Payment.class.isSealed(), "Payment must be sealed");
        assertEquals(Set.of(Card.class, BankTransfer.class, Wallet.class),
            Set.of(Payment.class.getPermittedSubclasses()));
        assertThrows(IllegalArgumentException.class, () -> new Card(eur("1"), "42", false));
    }

    @Test void eachOutcomeHasItsMessage() {
        assertEquals("Paid. Your reference is p-1.", Checkout.message(new Approved("p-1")));
        assertTrue(Checkout.message(new Declined("the bank did not answer", true)).endsWith("Try again."));
        assertTrue(Checkout.message(new Declined("the card is stolen", false)).endsWith("Use a different method."));
        assertTrue(Checkout.message(new Pending("p-2", 48)).contains("48 hours"));
    }
}
